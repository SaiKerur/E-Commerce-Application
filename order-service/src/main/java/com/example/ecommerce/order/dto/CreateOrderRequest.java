package com.example.ecommerce.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Request body for POST /api/orders (via Gateway).
 * userId comes from auth register/login response; triggers payment chain on submit.
 */
@Data
public class CreateOrderRequest {

    @NotNull
    private Long userId;

    @NotBlank
    private String productName;

    @NotNull
    @Min(1)
    private Integer quantity;

    @NotNull
    private BigDecimal unitPrice;

    private String paymentMethod;
}
