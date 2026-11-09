package com.example.bthsoa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record StatusRequest(
        @NotBlank
        @Pattern(regexp = "pending|completed|cancelled",
                 message = "Trạng thái phải là pending, completed hoặc cancelled")
        String status) {
}