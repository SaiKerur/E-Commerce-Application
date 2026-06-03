package com.example.ecommerce.payment.service;

import com.example.ecommerce.common.dto.NotificationRequest;
import com.example.ecommerce.common.dto.PaymentRequest;
import com.example.ecommerce.common.dto.PaymentResponse;
import com.example.ecommerce.payment.client.NotificationClient;
import com.example.ecommerce.payment.entity.Payment;
import com.example.ecommerce.payment.exception.PaymentException;
import com.example.ecommerce.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final NotificationClient notificationClient;

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        if (request.getAmount() == null || request.getAmount().signum() <= 0) {
            throw new PaymentException("Invalid payment amount");
        }

        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .userId(request.getUserId())
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .status("SUCCESS")
                .transactionId(transactionId)
                .paidAt(LocalDateTime.now())
                .build();

        payment = paymentRepository.save(payment);

        NotificationRequest notificationRequest = NotificationRequest.builder()
                .userId(request.getUserId())
                .orderId(request.getOrderId())
                .type("PAYMENT_SUCCESS")
                .message("Payment of " + request.getAmount() + " completed for order #" + request.getOrderId())
                .channel("EMAIL")
                .build();

        notificationClient.sendNotification(notificationRequest);

        return toResponse(payment);
    }

    public PaymentResponse getPaymentByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new PaymentException("Payment not found for order: " + orderId));
        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .orderId(payment.getOrderId())
                .userId(payment.getUserId())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .transactionId(payment.getTransactionId())
                .paidAt(payment.getPaidAt())
                .build();
    }
}
