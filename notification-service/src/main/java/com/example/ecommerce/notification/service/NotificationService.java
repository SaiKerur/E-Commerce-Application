package com.example.ecommerce.notification.service;

import com.example.ecommerce.common.dto.NotificationRequest;
import com.example.ecommerce.common.dto.NotificationResponse;
import com.example.ecommerce.notification.entity.Notification;
import com.example.ecommerce.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Persists notification records in notification_db.
 * EMAIL channel is simulated (logged + saved); no external mail provider is used.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public NotificationResponse sendNotification(NotificationRequest request) {
        log.info("Sending {} notification to user {} via {}: {}",
                request.getType(), request.getUserId(), request.getChannel(), request.getMessage());

        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .orderId(request.getOrderId())
                .type(request.getType())
                .message(request.getMessage())
                .channel(request.getChannel() != null ? request.getChannel() : "EMAIL")
                .status("SENT")
                .sentAt(LocalDateTime.now())
                .build();
        // returns back up the chain
        notification = notificationRepository.save(notification);
        return toResponse(notification);
    }

    public List<NotificationResponse> getNotificationsByUserId(Long userId) {
        return notificationRepository.findByUserIdOrderBySentAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    private NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .userId(notification.getUserId())
                .orderId(notification.getOrderId())
                .type(notification.getType())
                .message(notification.getMessage())
                .channel(notification.getChannel())
                .status(notification.getStatus())
                .sentAt(notification.getSentAt())
                .build();
    }
}
