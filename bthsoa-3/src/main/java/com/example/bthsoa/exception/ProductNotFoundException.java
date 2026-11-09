package com.example.bthsoa.exception;

public class ProductNotFoundException extends RuntimeException {

	public ProductNotFoundException(Integer id) {
		super("Không tìm thấy sản phẩm có id = " + id);
	}
}
