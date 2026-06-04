package com.example.ecommerce.payment.controller;

import com.example.ecommerce.common.dto.ApiResponse;
import com.example.ecommerce.common.dto.PaymentRequest;
import com.example.ecommerce.common.dto.PaymentResponse;
import com.example.ecommerce.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * REST entry point for payments (Gateway: /api/payments/**).
 * <p>
 * POST /process is invoked internally by order-service (Feign), not usually by clients.
 * GET /order/{orderId} is for clients to look up payment after placing an order.
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /** Called by order-service via PaymentClient (Feign) during order placement. */
    @PostMapping("/process")
    public ApiResponse<PaymentResponse> processPayment(@RequestBody PaymentRequest request) {
        return ApiResponse.ok("Payment processed successfully", paymentService.processPayment(request));
    }

    @GetMapping("/order/{orderId}")
    public ApiResponse<PaymentResponse> getPaymentByOrder(@PathVariable Long orderId) {
        return ApiResponse.ok(paymentService.getPaymentByOrderId(orderId));
    }
}
