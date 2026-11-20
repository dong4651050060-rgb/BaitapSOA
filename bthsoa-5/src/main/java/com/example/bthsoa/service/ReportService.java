package com.example.bthsoa.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.example.bthsoa.client.OrderClient;
import com.example.bthsoa.client.ProductClient;
import com.example.bthsoa.dto.OrderInfo;
import com.example.bthsoa.dto.OrderItemInfo;
import com.example.bthsoa.dto.ProductInfo;
import com.example.bthsoa.exception.ApiException;
import com.example.bthsoa.model.OrderReport;
import com.example.bthsoa.model.ProductReport;
import com.example.bthsoa.repository.OrderReportRepository;
import com.example.bthsoa.repository.ProductReportRepository;

@Component
public class ReportService {

    private final ProductClient productClient;
    private final OrderClient orderClient;
    private final OrderReportRepository orderReportRepo;
    private final ProductReportRepository productReportRepo;
    private final BigDecimal costRatio;

    public ReportService(ProductClient productClient, OrderClient orderClient,
                         OrderReportRepository orderReportRepo, ProductReportRepository productReportRepo,
                         @Value("${report.cost-ratio}") BigDecimal costRatio) {
        this.productClient = productClient;
        this.orderClient = orderClient;
        this.orderReportRepo = orderReportRepo;
        this.productReportRepo = productReportRepo;
        this.costRatio = costRatio;
    }

    private BigDecimal costOf(OrderItemInfo item) {
        return item.unitPrice()
                .multiply(costRatio)
                .multiply(BigDecimal.valueOf(item.quantity()))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private ProductReport summarize(Integer productId, List<OrderItemInfo> items) {
        int sold = items.stream().mapToInt(OrderItemInfo::quantity).sum();
        BigDecimal revenue = items.stream()
                .map(OrderItemInfo::totalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cost = items.stream()
                .map(this::costOf)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        ProductReport report = new ProductReport();
        report.setProductId(productId);
        report.setTotalSold(sold);
        report.setRevenue(revenue);
        report.setCost(cost);
        report.setProfit(revenue.subtract(cost));
        return report;
    }

    private Set<Integer> cancelledOrderIds(String authHeader) {
        return orderClient.getOrders(authHeader).stream()
                .filter(o -> "cancelled".equals(o.status()))
                .map(OrderInfo::id)
                .collect(Collectors.toSet());
    }

    public OrderReport createOrderReport(Integer orderId, String authHeader) {
        if (orderReportRepo.existsByOrderId(orderId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Đã có báo cáo cho đơn hàng id = " + orderId);
        }
        OrderInfo order = orderClient.getOrder(orderId, authHeader);
        if (order == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Đơn hàng id = " + orderId + " không tồn tại");
        }
        if ("cancelled".equals(order.status())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Không báo cáo đơn hàng đã hủy");
        }

        List<OrderItemInfo> items = orderClient.getItems(authHeader).stream()
                .filter(i -> orderId.equals(i.orderId()))
                .toList();

        Map<Integer, List<OrderItemInfo>> byProduct = items.stream()
                .collect(Collectors.groupingBy(OrderItemInfo::productId));
        List<ProductReport> productReports = new ArrayList<>();
        byProduct.forEach((productId, list) -> productReports.add(summarize(productId, list)));

        BigDecimal revenue = productReports.stream().map(ProductReport::getRevenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cost = productReports.stream().map(ProductReport::getCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        OrderReport report = new OrderReport();
        report.setOrderId(orderId);
        report.setTotalRevenue(revenue);
        report.setTotalCost(cost);
        report.setTotalProfit(revenue.subtract(cost));
        report = orderReportRepo.save(report);

        for (ProductReport p : productReports) {
            p.setOrderReportId(report.getId());
        }
        productReportRepo.saveAll(productReports);
        return report;
    }

    /** Báo cáo tổng hợp một sản phẩm trên mọi đơn hàng chưa bị hủy */
    public ProductReport createProductReport(Integer productId, String authHeader) {
        ProductInfo product = productClient.getProduct(productId, authHeader);
        if (product == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Sản phẩm id = " + productId + " không tồn tại");
        }

        Set<Integer> cancelled = cancelledOrderIds(authHeader);
        List<OrderItemInfo> items = orderClient.getItems(authHeader).stream()
                .filter(i -> productId.equals(i.productId()) && !cancelled.contains(i.orderId()))
                .toList();

        return productReportRepo.save(summarize(productId, items));
    }
}