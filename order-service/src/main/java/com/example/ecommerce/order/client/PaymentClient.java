package com.example.ecommerce.order.client;

import com.example.ecommerce.common.dto.ApiResponse;
import com.example.ecommerce.common.dto.PaymentRequest;
import com.example.ecommerce.common.dto.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * OpenFeign client — order-service calls payment-service directly via Eureka.
 * <p>
 * Target: POST http://payment-service/api/payments/process
 * (same endpoint exposed by PaymentController; not routed through API Gateway)
 */
@FeignClient(name = "payment-service")
public interface PaymentClient {

    @PostMapping("/api/payments/process")
    ApiResponse<PaymentResponse> processPayment(@RequestBody PaymentRequest request);
}
