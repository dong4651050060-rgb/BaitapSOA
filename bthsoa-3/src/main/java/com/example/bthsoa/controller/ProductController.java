package com.example.bthsoa.controller;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.example.bthsoa.dto.ProductRequest;
import com.example.bthsoa.exception.ProductNotFoundException;
import com.example.bthsoa.model.Product;
import com.example.bthsoa.repository.ProductRepository;

import jakarta.validation.Valid;

/**
 * Controller của dịch vụ quản lý sản phẩm.
 * Mọi request vào /products/** đều đã đi qua AuthInterceptor (xác thực token) trước khi tới đây.
 */
@RestController
@RequestMapping("/products")
@Tag(name = "Products", description = "Quản lý sản phẩm")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

	private final ProductRepository productRepository;

	public ProductController(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	/** GET /products : lấy danh sách tất cả sản phẩm */
	@GetMapping
	public List<Product> getAll() {
		return productRepository.findAll();
	}

	/** GET /products/{id} : lấy chi tiết một sản phẩm (404 nếu không có) */
	@GetMapping("/{id}")
	public Product getById(@PathVariable Integer id) {
		return productRepository.findById(id)
				.orElseThrow(() -> new ProductNotFoundException(id));
	}

	/** POST /products : thêm sản phẩm mới -> 201 Created + header Location */
	@PostMapping
	public ResponseEntity<Product> create(@Valid @RequestBody ProductRequest request) {
		Product product = new Product();
		applyRequest(product, request);

		Product saved = productRepository.save(product);

		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(saved.getId())
				.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	/** PUT /products/{id} : cập nhật thông tin sản phẩm (404 nếu không có) */
	@PutMapping("/{id}")
	public Product update(@PathVariable Integer id, @Valid @RequestBody ProductRequest request) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ProductNotFoundException(id));

		applyRequest(product, request);
		product.setUpdatedAt(LocalDateTime.now()); // cập nhật cột updated_at

		return productRepository.save(product);
	}

	/** DELETE /products/{id} : xóa sản phẩm -> 204 No Content (404 nếu không có) */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Integer id) {
		if (!productRepository.existsById(id)) {
			throw new ProductNotFoundException(id);
		}
		productRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	/** Chép dữ liệu từ request sang entity (dùng chung cho POST và PUT). */
	private void applyRequest(Product product, ProductRequest request) {
		product.setName(request.name().trim());
		product.setDescription(request.description());
		product.setPrice(request.price());
		product.setQuantity(request.quantity());
	}
}
