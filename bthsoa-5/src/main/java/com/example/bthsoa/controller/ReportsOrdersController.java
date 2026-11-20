package com.example.bthsoa.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import com.example.bthsoa.dto.OrderReportRequest;
import com.example.bthsoa.exception.ApiException;
import com.example.bthsoa.model.OrderReport;
import com.example.bthsoa.repository.OrderReportRepository;
import com.example.bthsoa.repository.ProductReportRepository;
import com.example.bthsoa.service.ReportService;

@RestController
@RequestMapping("/reports/orders")
@SecurityRequirement(name = "bearerAuth")
public class ReportsOrdersController {

    private final OrderReportRepository repo;
    private final ProductReportRepository productRepo;
    private final ReportService service;

    public ReportsOrdersController(OrderReportRepository repo, ProductReportRepository productRepo,
                                   ReportService service) {
        this.repo = repo;
        this.productRepo = productRepo;
        this.service = service;
    }

    private OrderReport find(Integer id) {
        return repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                "Không tìm thấy báo cáo đơn hàng có id = " + id));
    }

    /** GET /reports/orders */
    @GetMapping
    public List<OrderReport> getAll() {
        return repo.findAll();
    }

    /** GET /reports/orders/{id} */
    @GetMapping("/{id}")
    public OrderReport getById(@PathVariable Integer id) {
        return find(id);
    }

    /** POST /reports/orders -> 201 */
    @PostMapping
    public ResponseEntity<OrderReport> create(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
            @Valid @RequestBody OrderReportRequest request) {
        OrderReport report = service.createOrderReport(request.orderId(), authHeader);
        return ResponseEntity.created(URI.create("/reports/orders/" + report.getId())).body(report);
    }

    /** DELETE /reports/orders/{id}: xóa cả báo cáo sản phẩm thuộc đơn này -> 204 */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        OrderReport report = find(id);
        productRepo.deleteByOrderReportId(id);
        repo.delete(report);
        return ResponseEntity.noContent().build();
    }
}