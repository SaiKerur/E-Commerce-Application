package com.example.ecommerce.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Authentication microservice (port 8081, database: auth_db).
 * <p>
 * Standalone service — does NOT call other microservices. Handles user
 * registration, login, and JWT generation. Other services store userId as a
 * reference but do not validate users against this service.
 */
@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
