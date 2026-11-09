package com.example.bthsoa.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemInput(
        @NotNull(message = "productId là bắt buộc") Integer productId,
        @NotNull @Min(value = 1, message = "Số lượng phải >= 1") Integer quantity) {
}