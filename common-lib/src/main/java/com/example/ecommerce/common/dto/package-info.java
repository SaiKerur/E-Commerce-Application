/**
 * Shared DTOs consumed by order, payment, and notification services.
 * <p>
 * This module holds data contracts only — no business logic, entities, or DB access.
 * Inter-service payloads:
 * <ul>
 *   <li>{@link com.example.ecommerce.common.dto.PaymentRequest} / {@link com.example.ecommerce.common.dto.PaymentResponse} — order-service ↔ payment-service</li>
 *   <li>{@link com.example.ecommerce.common.dto.NotificationRequest} / {@link com.example.ecommerce.common.dto.NotificationResponse} — payment-service ↔ notification-service</li>
 *   <li>{@link com.example.ecommerce.common.dto.ApiResponse} — standard wrapper for all REST responses</li>
 * </ul>
 */
package com.example.ecommerce.common.dto;
