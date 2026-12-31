package com.ecommerce.order.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.ecommerce.order.dto.ProductResponse;

@Component
public class ProductClient {

    private final RestClient restClient;
    private final String internalServiceToken;

    public ProductClient(
                @Qualifier("loadBalancedRestClientBuilder")
                RestClient.Builder builder,
                @Value("${internal.service.token}") String internalServiceToken) {

        this.restClient = builder
                .baseUrl("http://PRODUCT-SERVICE")
                .build();

        this.internalServiceToken = internalServiceToken;
        }

    public ProductResponse getProductById(
            Long productId,
            String authorizationHeader) {

        return restClient.get()
                .uri("/api/products/{id}", productId)
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(ProductResponse.class);
    }

    public void deductStock(
            Long orderId,
            Long productId,
            Integer quantity) {

        restClient.patch()
                .uri("/api/products/{id}/stock/deduct", productId)
                .header("X-Internal-Service-Token", internalServiceToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of(
                        "orderId", orderId,
                        "quantity", quantity
                ))
                .retrieve()
                .toBodilessEntity();
    }
}