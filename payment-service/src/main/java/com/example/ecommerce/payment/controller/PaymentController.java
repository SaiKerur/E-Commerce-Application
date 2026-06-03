package com.example.ecommerce.payment.controller;

import com.example.ecommerce.common.dto.ApiResponse;
import com.example.ecommerce.common.dto.PaymentRequest;
import com.example.ecommerce.common.dto.PaymentResponse;
import com.example.ecommerce.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/process")
    public ApiResponse<PaymentResponse> processPayment(@RequestBody PaymentRequest request) {
        return ApiResponse.ok("Payment processed successfully", paymentService.processPayment(request));
    }

    @GetMapping("/order/{orderId}")
    public ApiResponse<PaymentResponse> getPaymentByOrder(@PathVariable Long orderId) {
        return ApiResponse.ok(paymentService.getPaymentByOrderId(orderId));
    }
}
