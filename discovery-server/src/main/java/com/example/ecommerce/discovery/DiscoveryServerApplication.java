package com.example.ecommerce.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka service registry (port 8761).
 * <p>
 * Start this FIRST. Every other microservice registers here on startup so the
 * API Gateway and OpenFeign clients can resolve service names (e.g. "payment-service")
 * to actual host:port without hard-coded URLs.
 * <p>
 * Dashboard: http://localhost:8761
 */
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServerApplication.class, args);
    }
}
