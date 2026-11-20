package com.example.bthsoa.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.example.bthsoa.dto.ProductInfo;

@Component
public class ProductClient {

    private final RestClient restClient;

    public ProductClient(@Value("${product.service.url}") String url) {
        this.restClient = ServiceHttp.create(url);
    }

    public ProductInfo getProduct(Integer id, String authHeader) {
        return ServiceHttp.call("quản lý sản phẩm", () -> restClient.get()
                .uri("/products/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .retrieve()
                .body(ProductInfo.class));
    }
}