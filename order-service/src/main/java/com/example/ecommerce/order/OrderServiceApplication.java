package com.example.ecommerce.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Order microservice (port 8082, database: order_db).
 * <p>
 * Orchestrates the main business flow: when an order is placed, this service
 * calls payment-service via {@link com.example.ecommerce.order.client.PaymentClient}
 * (OpenFeign). Payment then calls notification-service automatically.
 */
@SpringBootApplication
@EnableFeignClients
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
