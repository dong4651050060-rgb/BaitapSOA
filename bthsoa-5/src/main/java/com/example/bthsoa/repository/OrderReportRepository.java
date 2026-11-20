package com.example.bthsoa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.bthsoa.model.OrderReport;

public interface OrderReportRepository extends JpaRepository<OrderReport, Integer> {
    boolean existsByOrderId(Integer orderId);
}