package com.example.ecommerce.order.exception;

import com.example.ecommerce.common.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OrderException.class)
    public ResponseEntity<ApiResponse<Void>> handleOrderException(OrderException ex) {
        // DEBUG-BP: UP-O03 — Order error response. Inspect: ex.getMessage()
        return ResponseEntity.badRequest().body(ApiResponse.error(ex.getMessage()));
    }
}
