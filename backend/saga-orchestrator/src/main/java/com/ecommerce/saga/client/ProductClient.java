package com.ecommerce.saga.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ProductClient {

    private final RestClient restClient;
    private final String internalServiceToken;

    public ProductClient(
            @LoadBalanced RestClient.Builder builder,
            @Value("${internal.service.token}") String internalServiceToken) {

        this.restClient = builder
                .baseUrl("http://PRODUCT-SERVICE")
                .build();

        this.internalServiceToken = internalServiceToken;
    }

    public void reserveStock(Long orderId, Long productId, Integer quantity) {

        restClient.post()
                .uri("/api/products/inventory/reservations")
                .header("X-Internal-Service-Token", internalServiceToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new InventoryReservationRequest(orderId, productId, quantity))
                .retrieve()
                .toBodilessEntity();
    }

    public void commitReservation(Long orderId, Long productId) {

        restClient.patch()
                .uri("/api/products/inventory/reservations/{orderId}/{productId}/commit",
                        orderId, productId)
                .header("X-Internal-Service-Token", internalServiceToken)
                .retrieve()
                .toBodilessEntity();
    }

    private record InventoryReservationRequest(
            Long orderId,
            Long productId,
            Integer quantity) {
    }

    public void commitAllReservations(Long orderId) {

        restClient.patch()
                .uri("/api/products/inventory/reservations/{orderId}/commit", orderId)
                .header("X-Internal-Service-Token", internalServiceToken)
                .retrieve()
                .toBodilessEntity();
    }

    public void releaseAllReservations(Long orderId) {

        restClient.patch()
                .uri("/api/products/inventory/reservations/{orderId}/release", orderId)
                .header("X-Internal-Service-Token", internalServiceToken)
                .retrieve()
                .toBodilessEntity();
    }
}