package com.example.bthsoa.model;

import java.math.BigDecimal;
import jakarta.persistence.*;

@Entity
@Table(name = "product_reports")
public class ProductReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "order_report_id")
    private Integer orderReportId;

    @Column(name = "product_id", nullable = false)
    private Integer productId;

    @Column(name = "total_sold", nullable = false)
    private Integer totalSold;

    @Column(name = "revenue", nullable = false, precision = 10, scale = 2)
    private BigDecimal revenue;

    @Column(name = "cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal cost;

    @Column(name = "profit", nullable = false, precision = 10, scale = 2)
    private BigDecimal profit;

    public Integer getId() { return id; }
    public Integer getOrderReportId() { return orderReportId; }
    public void setOrderReportId(Integer orderReportId) { this.orderReportId = orderReportId; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public Integer getTotalSold() { return totalSold; }
    public void setTotalSold(Integer totalSold) { this.totalSold = totalSold; }
    public BigDecimal getRevenue() { return revenue; }
    public void setRevenue(BigDecimal revenue) { this.revenue = revenue; }
    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
    public BigDecimal getProfit() { return profit; }
    public void setProfit(BigDecimal profit) { this.profit = profit; }
}