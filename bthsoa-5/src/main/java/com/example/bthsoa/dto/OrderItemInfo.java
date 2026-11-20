package com.example.bthsoa.dto;

import java.math.BigDecimal;

public record OrderItemInfo(Integer id, Integer orderId, Integer productId,
                            Integer quantity, BigDecimal unitPrice, BigDecimal totalPrice) {}