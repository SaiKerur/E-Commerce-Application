package com.example.ecommerce.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Payment microservice (port 8083, database: payment_db).
 * <p>
 * Called by order-service (Feign) when an order is placed. After saving a
 * successful payment, calls notification-service via
 * {@link com.example.ecommerce.payment.client.NotificationClient}.
 */
@SpringBootApplication
@EnableFeignClients
public class PaymentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
