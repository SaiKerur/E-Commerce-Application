package com.example.ecommerce.order.service;

import com.example.ecommerce.common.dto.ApiResponse;
import com.example.ecommerce.common.dto.PaymentRequest;
import com.example.ecommerce.common.dto.PaymentResponse;
import com.example.ecommerce.order.client.PaymentClient;
import com.example.ecommerce.order.dto.CreateOrderRequest;
import com.example.ecommerce.order.dto.OrderResponse;
import com.example.ecommerce.order.entity.Order;
import com.example.ecommerce.order.exception.OrderException;
import com.example.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final PaymentClient paymentClient;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        BigDecimal totalAmount = request.getUnitPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        Order order = Order.builder()
                .userId(request.getUserId())
                .productName(request.getProductName())
                .quantity(request.getQuantity())
                .totalAmount(totalAmount)
                .status("PENDING_PAYMENT")
                .createdAt(LocalDateTime.now())
                .build();

        order = orderRepository.save(order);

        PaymentRequest paymentRequest = PaymentRequest.builder()
                .orderId(order.getId())
                .userId(request.getUserId())
                .amount(totalAmount)
                .paymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "CARD")
                .build();

        ApiResponse<PaymentResponse> paymentResponse = paymentClient.processPayment(paymentRequest);
        if (paymentResponse == null || !paymentResponse.isSuccess() || paymentResponse.getData() == null) {
            order.setStatus("PAYMENT_FAILED");
            orderRepository.save(order);
            throw new OrderException("Payment processing failed");
        }

        PaymentResponse payment = paymentResponse.getData();
        order.setStatus("CONFIRMED");
        order.setPaymentTransactionId(payment.getTransactionId());
        order = orderRepository.save(order);

        return toResponse(order);
    }

    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderException("Order not found"));
        return toResponse(order);
    }

    public List<OrderResponse> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    private OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .productName(order.getProductName())
                .quantity(order.getQuantity())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .paymentTransactionId(order.getPaymentTransactionId())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
