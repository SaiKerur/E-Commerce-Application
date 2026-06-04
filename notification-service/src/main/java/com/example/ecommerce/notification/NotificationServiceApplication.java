package com.example.ecommerce.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Notification microservice (port 8084, database: notification_db).
 * <p>
 * End of the internal call chain: payment-service -> notification-service.
 * Persists notification records (EMAIL channel is simulated/logged, not sent
 * to a real provider). Start before payment-service at runtime.
 */
@SpringBootApplication
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
