package com.example.bthsoa.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import com.example.bthsoa.dto.ReportRequest;
import com.example.bthsoa.exception.ApiException;
import com.example.bthsoa.model.ProductReport;
import com.example.bthsoa.repository.ProductReportRepository;
import com.example.bthsoa.service.ReportService;

@RestController
@RequestMapping("/reports/products")
@SecurityRequirement(name = "bearerAuth")
public class ReportsProductsController {

    private final ProductReportRepository repo;
    private final ReportService service;

    public ReportsProductsController(ProductReportRepository repo, ReportService service) {
        this.repo = repo;
        this.service = service;
    }

    private ProductReport find(Integer id) {
        return repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                "Không tìm thấy báo cáo sản phẩm có id = " + id));
    }

    /** GET /reports/products */
    @GetMapping
    public List<ProductReport> getAll() {
        return repo.findAll();
    }

    /** GET /reports/products/{id} */
    @GetMapping("/{id}")
    public ProductReport getById(@PathVariable Integer id) {
        return find(id);
    }

    /** POST /reports/products -> 201 */
    @PostMapping
    public ResponseEntity<ProductReport> create(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
            @Valid @RequestBody ReportRequest request) {
        ProductReport report = service.createProductReport(request.productId(), authHeader);
        return ResponseEntity.created(URI.create("/reports/products/" + report.getId())).body(report);
    }

    /** DELETE /reports/products/{id} -> 204 */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        repo.delete(find(id));
        return ResponseEntity.noContent().build();
    }
}