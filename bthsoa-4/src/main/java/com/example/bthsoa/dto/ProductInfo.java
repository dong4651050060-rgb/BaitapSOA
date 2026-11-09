package com.example.bthsoa.dto;

import java.math.BigDecimal;

public record ProductInfo(Integer id, String name, BigDecimal price, Integer quantity) {
}