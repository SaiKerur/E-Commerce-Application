package com.example.ecommerce.order.controller;

import com.example.ecommerce.common.dto.ApiResponse;
import com.example.ecommerce.order.dto.CreateOrderRequest;
import com.example.ecommerce.order.dto.OrderResponse;
import com.example.ecommerce.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST entry point for orders (reached via Gateway: /api/orders/**).
 * <p>
 * POST / triggers the cross-service chain: Order -> Payment -> Notification.
 * GET endpoints are read-only and stay within order-service / order_db.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * Main orchestration entry point. One HTTP call from the client runs payment
     * and notification automatically inside OrderService.createOrder().
     */
    @PostMapping
    public ApiResponse<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.ok("Order placed successfully", orderService.createOrder(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> getOrder(@PathVariable Long id) {
        return ApiResponse.ok(orderService.getOrderById(id));
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<List<OrderResponse>> getUserOrders(@PathVariable Long userId) {
        return ApiResponse.ok(orderService.getOrdersByUserId(userId));
    }
}
