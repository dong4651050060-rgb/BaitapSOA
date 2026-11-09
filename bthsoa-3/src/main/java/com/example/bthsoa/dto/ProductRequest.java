package com.example.bthsoa.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Dữ liệu client gửi lên khi thêm (POST) hoặc cập nhật (PUT) sản phẩm.
 * Không có id / createdAt / updatedAt vì các giá trị này do server quản lý.
 */
public record ProductRequest(

		@NotBlank(message = "Tên sản phẩm không được để trống")
		@Size(max = 255, message = "Tên sản phẩm tối đa 255 ký tự")
		String name,

		String description,

		@NotNull(message = "Giá sản phẩm là bắt buộc")
		@DecimalMin(value = "0.0", message = "Giá sản phẩm không được âm")
		@Digits(integer = 8, fraction = 2, message = "Giá tối đa 8 chữ số nguyên và 2 chữ số thập phân")
		BigDecimal price,

		@NotNull(message = "Số lượng là bắt buộc")
		@Min(value = 0, message = "Số lượng không được âm")
		Integer quantity) {
}
