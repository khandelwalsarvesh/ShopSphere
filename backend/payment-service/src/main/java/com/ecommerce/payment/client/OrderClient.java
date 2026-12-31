package com.ecommerce.payment.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.ecommerce.payment.dto.OrderDetailsResponse;

@Component
public class OrderClient {

    private final RestClient restClient;
    private final String internalServiceToken;

    public OrderClient(
            @LoadBalanced RestClient.Builder builder,
            @Value("${internal.service.token}") String internalServiceToken) {

        this.restClient = builder
                .baseUrl("http://ORDER-SERVICE")
                .build();

        this.internalServiceToken = internalServiceToken;
    }

    public OrderDetailsResponse getOrderById(
            Long orderId,
            String authorizationHeader) {

        return restClient.get()
                .uri("/api/orders/{id}", orderId)
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(OrderDetailsResponse.class);
    }

    public void confirmOrder(Long orderId) {

        restClient.patch()
                .uri("/api/orders/{id}/status", orderId)
                .header("X-Internal-Service-Token", internalServiceToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("status", "CONFIRMED"))
                .retrieve()
                .toBodilessEntity();
    }
}