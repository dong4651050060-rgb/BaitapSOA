package com.example.bthsoa.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemUpdateRequest(
        @NotNull @Min(value = 1, message = "Số lượng phải >= 1") Integer quantity) {
}