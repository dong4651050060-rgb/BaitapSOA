package com.example.bthsoa.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record OrderRequest(
        @NotBlank(message = "Tên khách hàng không được để trống")
        @Size(max = 255) String customerName,

        @NotBlank(message = "Email khách hàng không được để trống")
        @Email(message = "Email không hợp lệ")
        @Size(max = 255) String customerEmail,

        @NotEmpty(message = "Đơn hàng phải có ít nhất một mặt hàng")
        @Valid List<OrderItemInput> items) {
}