package com.example.ecommerce.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Shared contract: order-service -> payment-service (via PaymentClient / Feign).
 * Built in OrderService after the order row is saved to order_db.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    private Long orderId;
    private Long userId;
    private BigDecimal amount;
    private String paymentMethod;
}
