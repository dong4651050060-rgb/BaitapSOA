package com.example.bthsoa.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.example.bthsoa.client.ProductClient;
import com.example.bthsoa.dto.ProductInfo;
import com.example.bthsoa.exception.ApiException;
import com.example.bthsoa.model.Order;
import com.example.bthsoa.model.OrderItem;
import com.example.bthsoa.repository.OrderItemRepository;
import com.example.bthsoa.repository.OrderRepository;

@Component
public class OrderSupport {

    private final OrderRepository orderRepository;
    private final OrderItemRepository itemRepository;
    private final ProductClient productClient;

    public OrderSupport(OrderRepository orderRepository, OrderItemRepository itemRepository,
                        ProductClient productClient) {
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.productClient = productClient;
    }

    public Order findOrder(Integer id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy đơn hàng có id = " + id));
    }

    public OrderItem buildItem(Integer productId, Integer quantity, String authHeader) {
        ProductInfo product = productClient.findProduct(productId, authHeader);
        if (product == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Sản phẩm có id = " + productId + " không tồn tại");
        }
        if (quantity > product.quantity()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Sản phẩm '" + product.name()
                    + "' chỉ còn " + product.quantity() + " trong kho (yêu cầu " + quantity + ")");
        }

        OrderItem item = new OrderItem();
        item.setProductId(productId);
        item.setProductName(product.name());
        item.setQuantity(quantity);
        item.setUnitPrice(product.price()); // giá tại thời điểm đặt hàng
        item.recalculateTotal();
        return item;
    }

    public void refreshTotal(Integer orderId) {
        Order order = findOrder(orderId);
        List<OrderItem> items = itemRepository.findByOrderId(orderId);
        BigDecimal total = items.stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(total);
        orderRepository.save(order);
    }
}