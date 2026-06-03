package com.example.ecommerce.notification.controller;

import com.example.ecommerce.common.dto.ApiResponse;
import com.example.ecommerce.common.dto.NotificationRequest;
import com.example.ecommerce.common.dto.NotificationResponse;
import com.example.ecommerce.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    public ApiResponse<NotificationResponse> sendNotification(@RequestBody NotificationRequest request) {
        return ApiResponse.ok("Notification sent successfully", notificationService.sendNotification(request));
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<List<NotificationResponse>> getUserNotifications(@PathVariable Long userId) {
        return ApiResponse.ok(notificationService.getNotificationsByUserId(userId));
    }
}
