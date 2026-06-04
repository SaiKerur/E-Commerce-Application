package com.example.ecommerce.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Shared contract: payment-service -> notification-service (via NotificationClient / Feign).
 * Typically type=PAYMENT_SUCCESS, channel=EMAIL after a successful payment.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequest {

    private Long userId;
    private Long orderId;
    private String type;
    private String message;
    private String channel;
}
