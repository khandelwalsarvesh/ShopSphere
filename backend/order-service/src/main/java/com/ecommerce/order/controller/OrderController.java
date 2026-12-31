package com.ecommerce.order.controller;

import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.service.OrderService;
import com.ecommerce.order.dto.UpdateOrderStatusRequest;
import com.ecommerce.order.entity.OrderStatus;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final String internalServiceToken;

    public OrderController(
        OrderService orderService,
        @Value("${internal.service.token}") String internalServiceToken) {

        this.orderService = orderService;
        this.internalServiceToken = internalServiceToken;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {

        OrderResponse response = orderService.createOrder(
                request,
                authorizationHeader
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping({"", "/my-orders"})
    public ResponseEntity<List<OrderResponse>> getMyOrders() {

        List<OrderResponse> orders =
                orderService.getOrdersForCurrentUser();

        return ResponseEntity.ok(orders);
    }


    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(
            @PathVariable Long id) {

        OrderResponse order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateOrderStatus(
            @PathVariable Long id,
            @RequestHeader("X-Internal-Service-Token") String serviceToken,
            @Valid @RequestBody UpdateOrderStatusRequest request) {

        boolean validToken = MessageDigest.isEqual(
                internalServiceToken.getBytes(StandardCharsets.UTF_8),
                serviceToken.getBytes(StandardCharsets.UTF_8)
        );

        if (!validToken) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid internal service token"
            );
        }

        if (request.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Only payment confirmation is supported"
            );
        }

        orderService.confirmOrderAfterPayment(id);

        return ResponseEntity.ok("Order confirmed successfully");
    }
    @GetMapping("/{id}/internal-details")
    public ResponseEntity<OrderResponse> getOrderDetailsForSaga(
            @PathVariable Long id,
            @RequestHeader("X-Internal-Service-Token") String serviceToken) {

        boolean validToken = MessageDigest.isEqual(
                internalServiceToken.getBytes(StandardCharsets.UTF_8),
                serviceToken.getBytes(StandardCharsets.UTF_8)
        );

        if (!validToken) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid internal service token"
            );
        }

        OrderResponse order = orderService.getOrderDetailsForSaga(id);

        return ResponseEntity.ok(order);
    }
    
    @PatchMapping("/{id}/saga-confirm")
    public ResponseEntity<String> confirmOrderThroughSaga(
            @PathVariable Long id,
            @RequestHeader("X-Internal-Service-Token") String serviceToken) {

        boolean validToken = MessageDigest.isEqual(
                internalServiceToken.getBytes(StandardCharsets.UTF_8),
                serviceToken.getBytes(StandardCharsets.UTF_8)
        );

        if (!validToken) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid internal service token"
            );
        }

        orderService.confirmOrderAfterSaga(id);

        return ResponseEntity.ok(
                "Order confirmed successfully through Saga"
        );
    }
}
