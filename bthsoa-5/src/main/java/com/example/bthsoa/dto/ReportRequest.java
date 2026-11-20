package com.example.bthsoa.dto;

import jakarta.validation.constraints.NotNull;

public record ReportRequest(@NotNull(message = "productId là bắt buộc") Integer productId) {}