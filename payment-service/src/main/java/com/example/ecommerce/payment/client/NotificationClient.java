package com.example.ecommerce.payment.client;

import com.example.ecommerce.common.dto.ApiResponse;
import com.example.ecommerce.common.dto.NotificationRequest;
import com.example.ecommerce.common.dto.NotificationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service")
public interface NotificationClient {

    @PostMapping("/api/notifications/send")
    ApiResponse<NotificationResponse> sendNotification(@RequestBody NotificationRequest request);
}
