package com.example.bthsoa.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import com.example.bthsoa.dto.OrderItemRequest;
import com.example.bthsoa.dto.OrderItemUpdateRequest;
import com.example.bthsoa.exception.ApiException;
import com.example.bthsoa.model.OrderItem;
import com.example.bthsoa.repository.OrderItemRepository;
import com.example.bthsoa.service.OrderSupport;

@RestController
@RequestMapping("/order_items")
@SecurityRequirement(name = "bearerAuth")
public class OrderItemsController {

    private final OrderItemRepository itemRepository;
    private final OrderSupport support;

    public OrderItemsController(OrderItemRepository itemRepository, OrderSupport support) {
        this.itemRepository = itemRepository;
        this.support = support;
    }

    private OrderItem findItem(Integer id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy mặt hàng có id = " + id));
    }

    /** GET /order_items */
    @GetMapping
    public List<OrderItem> getAll() {
        return itemRepository.findAll();
    }

    /** GET /order_items/{id} */
    @GetMapping("/{id}")
    public OrderItem getById(@PathVariable Integer id) {
        return findItem(id);
    }

    /** POST /order_items  */
    @PostMapping
    public ResponseEntity<OrderItem> create(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
            @Valid @RequestBody OrderItemRequest request) {

        support.findOrder(request.orderId()); 
        OrderItem item = support.buildItem(request.productId(), request.quantity(), authHeader);
        item.setOrderId(request.orderId());
        item = itemRepository.save(item);

        support.refreshTotal(request.orderId());
        return ResponseEntity.created(URI.create("/order_items/" + item.getId())).body(item);
    }

    /** PUT /order_items/{id} */
    @PutMapping("/{id}")
    public OrderItem update(
            @PathVariable Integer id,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
            @Valid @RequestBody OrderItemUpdateRequest request) {

        OrderItem item = findItem(id);
        OrderItem checked = support.buildItem(item.getProductId(), request.quantity(), authHeader);

        item.setQuantity(request.quantity());
        item.setUnitPrice(checked.getUnitPrice());
        item.setProductName(checked.getProductName());
        item.recalculateTotal();
        item = itemRepository.save(item);

        support.refreshTotal(item.getOrderId());
        return item;
    }

    /** DELETE /order_items/{id} */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        OrderItem item = findItem(id);
        Integer orderId = item.getOrderId();
        itemRepository.delete(item);

        support.refreshTotal(orderId);
        return ResponseEntity.noContent().build();
    }
}