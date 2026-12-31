package com.ecommerce.saga.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.ecommerce.saga.dto.OrderResponse;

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

    public OrderResponse getOrderDetails(Long orderId) {

        return restClient.get()
                .uri("/api/orders/{id}/internal-details", orderId)
                .header("X-Internal-Service-Token", internalServiceToken)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(OrderResponse.class);
    }

    public void confirmOrderThroughSaga(Long orderId) {

        restClient.patch()
                .uri("/api/orders/{id}/saga-confirm", orderId)
                .header("X-Internal-Service-Token", internalServiceToken)
                .retrieve()
                .toBodilessEntity();
    }
}