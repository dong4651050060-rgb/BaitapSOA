package com.example.bthsoa.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.bthsoa.model.Product;
import com.example.bthsoa.repository.ProductRepository;

/**
 * Tạo sẵn vài sản phẩm mẫu khi ứng dụng khởi động, để GET /products có dữ liệu ngay.
 * Chỉ nạp khi bảng products đang trống, nên khởi động lại nhiều lần cũng không bị trùng.
 */
@Component
public class DataSeeder implements CommandLineRunner {

	private final ProductRepository productRepository;

	public DataSeeder(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Override
	public void run(String... args) {
		if (productRepository.count() > 0) {
			return; // đã có dữ liệu thì không nạp thêm
		}

		productRepository.saveAll(List.of(
				create("Laptop Dell Inspiron 14", "Laptop văn phòng, RAM 16GB, SSD 512GB", "15990000", 10),
				create("Điện thoại Samsung Galaxy A55", "Màn hình 6.6 inch, pin 5000mAh", "9490000", 25),
				create("Chuột không dây Logitech M331", "Chuột im lặng, kết nối USB receiver", "299000", 100),
				create("Bàn phím cơ Keychron K2", "Bluetooth, switch Brown, layout 75%", "1890000", 30),
				create("Màn hình LG 24 inch Full HD", "Tấm nền IPS, tần số quét 75Hz", "2790000", 15),
				create("Tai nghe Sony WH-CH520", "Tai nghe Bluetooth, pin 50 giờ", "1190000", 40)));
	}

	private Product create(String name, String description, String price, int quantity) {
		Product product = new Product();
		product.setName(name);
		product.setDescription(description);
		product.setPrice(new BigDecimal(price));
		product.setQuantity(quantity);
		return product;
	}
}