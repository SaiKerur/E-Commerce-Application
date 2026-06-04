package com.example.ecommerce.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Shared contract: notification-service response after sendNotification(). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private Long id;
    private Long userId;
    private Long orderId;
    private String type;
    private String message;
    private String channel;
    private String status;
    private LocalDateTime sentAt;
}
