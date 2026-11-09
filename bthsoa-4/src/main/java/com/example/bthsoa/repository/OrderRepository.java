package com.example.bthsoa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.bthsoa.model.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {
}