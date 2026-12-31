
package com.ecommerce.saga.consumer;

import com.ecommerce.saga.event.PaymentSucceededEvent;
import com.ecommerce.saga.service.SagaOrchestratorService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventConsumer {

    private final SagaOrchestratorService sagaService;

    public PaymentEventConsumer(
            SagaOrchestratorService sagaService) {
        this.sagaService = sagaService;
    }

    @KafkaListener(
        topics = "payment-succeeded",
        groupId = "saga-orchestrator-group"
    )
    public void consumePaymentSucceeded(
            PaymentSucceededEvent event) {

        System.out.println("Payment Success Event Received");
        System.out.println("Order ID: " + event.getOrderId());
        System.out.println("Payment ID: " + event.getPaymentId());

        sagaService.startSaga(
            event.getOrderId(),
            event.getPaymentId()
        );
    }
}