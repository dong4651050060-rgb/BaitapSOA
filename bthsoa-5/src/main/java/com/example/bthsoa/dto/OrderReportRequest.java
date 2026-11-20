package com.example.bthsoa.dto;

import jakarta.validation.constraints.NotNull;

public record OrderReportRequest(@NotNull(message = "orderId là bắt buộc") Integer orderId) {}