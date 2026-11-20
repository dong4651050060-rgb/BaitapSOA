package com.example.bthsoa.client;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.example.bthsoa.dto.OrderInfo;
import com.example.bthsoa.dto.OrderItemInfo;

@Component
public class OrderClient {

    private static final String SERVICE = "quản lý đơn hàng";
    private final RestClient restClient;

    public OrderClient(@Value("${order.service.url}") String url) {
        this.restClient = ServiceHttp.create(url);
    }

    public OrderInfo getOrder(Integer id, String authHeader) {
        return ServiceHttp.call(SERVICE, () -> restClient.get()
                .uri("/orders/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .retrieve()
                .body(OrderInfo.class));
    }

    public List<OrderInfo> getOrders(String authHeader) {
        List<OrderInfo> list = ServiceHttp.call(SERVICE, () -> restClient.get()
                .uri("/orders")
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .retrieve()
                .body(new ParameterizedTypeReference<List<OrderInfo>>() {}));
        return list == null ? List.of() : list;
    }

    public List<OrderItemInfo> getItems(String authHeader) {
        List<OrderItemInfo> list = ServiceHttp.call(SERVICE, () -> restClient.get()
                .uri("/order_items")
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .retrieve()
                .body(new ParameterizedTypeReference<List<OrderItemInfo>>() {}));
        return list == null ? List.of() : list;
    }
}