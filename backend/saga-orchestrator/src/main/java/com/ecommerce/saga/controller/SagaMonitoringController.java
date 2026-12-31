package com.ecommerce.saga.controller;

import com.ecommerce.saga.entity.OrderSaga;
import com.ecommerce.saga.repository.OrderSagaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/saga")
public class SagaMonitoringController {

    private final OrderSagaRepository sagaRepository;

    public SagaMonitoringController(OrderSagaRepository sagaRepository) {
        this.sagaRepository = sagaRepository;
    }

    @GetMapping("/{orderId}/status")
    public OrderSaga getSagaStatus(@PathVariable Long orderId) {

        return sagaRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Saga not found for Order ID: " + orderId
                ));
    }
}