package com.example.ecommerce.payment.exception;

import com.example.ecommerce.common.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<ApiResponse<Void>> handlePaymentException(PaymentException ex) {
        // DEBUG-BP: UP-P01 — Payment error response. Inspect: ex.getMessage()
        return ResponseEntity.badRequest().body(ApiResponse.error(ex.getMessage()));
    }
}
