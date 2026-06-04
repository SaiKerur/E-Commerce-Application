package com.example.ecommerce.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Single entry point for all external API calls (port 8080).
 * <p>
 * Clients send requests here; Spring Cloud Gateway forwards them to backend
 * services using Eureka (see application.properties routes). Start this LAST,
 * after all backend services are registered in Eureka.
 * <p>
 * Example: POST http://localhost:8080/api/orders -> order-service:8082
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
