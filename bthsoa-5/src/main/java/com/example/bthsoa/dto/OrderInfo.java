package com.example.bthsoa.dto;

import java.math.BigDecimal;

public record OrderInfo(Integer id, String status, BigDecimal totalAmount) {}