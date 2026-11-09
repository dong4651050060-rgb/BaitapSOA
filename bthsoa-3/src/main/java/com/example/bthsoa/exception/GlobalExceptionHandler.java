package com.example.bthsoa.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Gom việc xử lý lỗi về một chỗ để mọi lỗi đều trả JSON dạng {"message": "..."}
 * (cùng kiểu với service đăng nhập ở bài thực hành số 2).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	/** Không có sản phẩm với id yêu cầu -> 404 */
	@ExceptionHandler(ProductNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleNotFound(ProductNotFoundException ex) {
		return build(HttpStatus.NOT_FOUND, ex.getMessage(), null);
	}

	/** Dữ liệu gửi lên không hợp lệ (vi phạm @NotBlank, @Min, ...) -> 400 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
		Map<String, String> errors = new LinkedHashMap<>();
		ex.getBindingResult().getFieldErrors()
				.forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
		return build(HttpStatus.BAD_REQUEST, "Dữ liệu không hợp lệ", errors);
	}

	/** Body không phải JSON hợp lệ, hoặc sai kiểu dữ liệu (vd: price = "abc") -> 400 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, Object>> handleUnreadable(HttpMessageNotReadableException ex) {
		return build(HttpStatus.BAD_REQUEST, "Body gửi lên không phải JSON hợp lệ hoặc sai kiểu dữ liệu", null);
	}

	/** id trên URL không phải số nguyên (vd: /products/abc) -> 400 */
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
		return build(HttpStatus.BAD_REQUEST, "Tham số '" + ex.getName() + "' phải là số nguyên", null);
	}

	private ResponseEntity<Map<String, Object>> build(HttpStatus status, String message, Object errors) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("message", message);
		if (errors != null) {
			body.put("errors", errors);
		}
		return ResponseEntity.status(status).body(body);
	}
}
