package com.example.bthsoa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import com.example.bthsoa.model.ProductReport;

public interface ProductReportRepository extends JpaRepository<ProductReport, Integer> {
    @Transactional
    void deleteByOrderReportId(Integer orderReportId);
}