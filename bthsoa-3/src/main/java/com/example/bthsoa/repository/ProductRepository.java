package com.example.bthsoa.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bthsoa.model.Product;

/**
 * Spring Data JPA tự sinh sẵn các hàm truy vấn:
 * findAll(), findById(id), save(entity), existsById(id), deleteById(id)...
 */
public interface ProductRepository extends JpaRepository<Product, Integer> {
}
