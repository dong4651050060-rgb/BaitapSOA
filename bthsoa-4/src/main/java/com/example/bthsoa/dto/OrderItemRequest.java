package com.example.bthsoa.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(
        @NotNull(message = "orderId là bắt buộc") Integer orderId,
        @NotNull(message = "productId là bắt buộc") Integer productId,
        @NotNull @Min(value = 1, message = "Số lượng phải >= 1") Integer quantity) {
}