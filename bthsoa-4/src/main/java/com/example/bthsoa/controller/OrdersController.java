package com.example.bthsoa.controller;

import java.math.BigDecimal;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import com.example.bthsoa.dto.OrderRequest;
import com.example.bthsoa.dto.StatusRequest;
import com.example.bthsoa.model.Order;
import com.example.bthsoa.model.OrderItem;
import com.example.bthsoa.repository.OrderItemRepository;
import com.example.bthsoa.repository.OrderRepository;
import com.example.bthsoa.service.OrderSupport;

@RestController
@RequestMapping("/orders")
@SecurityRequirement(name = "bearerAuth")
public class OrdersController {

    private final OrderRepository orderRepository;
    private final OrderItemRepository itemRepository;
    private final OrderSupport support;

    public OrdersController(OrderRepository orderRepository, OrderItemRepository itemRepository,
                            OrderSupport support) {
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.support = support;
    }

    /** GET /orders */
    @GetMapping
    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    /** GET /orders/{id} */
    @GetMapping("/{id}")
    public Order getById(@PathVariable Integer id) {
        return support.findOrder(id);
    }

    /** POST /orders */
    @PostMapping
    public ResponseEntity<Order> create(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
            @Valid @RequestBody OrderRequest request) {

        List<OrderItem> items = new ArrayList<>();
        for (var input : request.items()) {
            items.add(support.buildItem(input.productId(), input.quantity(), authHeader));
        }

        Order order = new Order();
        order.setCustomerName(request.customerName().trim());
        order.setCustomerEmail(request.customerEmail().trim());
        order.setStatus(Order.PENDING);
        order.setTotalAmount(BigDecimal.ZERO);
        order = orderRepository.save(order);

        for (OrderItem item : items) {
            item.setOrderId(order.getId());
        }
        itemRepository.saveAll(items);

        BigDecimal total = items.stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(total);
        order = orderRepository.save(order);

        return ResponseEntity.created(URI.create("/orders/" + order.getId())).body(order);
    }

    /** PUT /orders/{id}  */
    @PutMapping("/{id}")
    public Order updateStatus(@PathVariable Integer id, @Valid @RequestBody StatusRequest request) {
        Order order = support.findOrder(id);
        order.setStatus(request.status());
        return orderRepository.save(order);
    }

    /** DELETE /orders/{id}  */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        Order order = support.findOrder(id);
        itemRepository.deleteByOrderId(id);
        orderRepository.delete(order);
        return ResponseEntity.noContent().build();
    }
}