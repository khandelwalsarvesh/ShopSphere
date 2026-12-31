
package com.ecommerce.notification.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.ecommerce.notification.event.OrderConfirmedEvent;
import com.ecommerce.notification.service.NotificationProcessingService;

@Service
public class OrderKafkaConsumer {

    private final NotificationProcessingService processingService;

    public OrderKafkaConsumer(
            NotificationProcessingService processingService) {
        this.processingService = processingService;
    }

    @KafkaListener(
        topics = "order-confirmed",
        groupId = "notification-service-group"
    )
    public void consumeOrderConfirmed(OrderConfirmedEvent event) {

        System.out.println("=================================");
        System.out.println("ORDER CONFIRMATION EVENT RECEIVED");
        System.out.println("Order ID: " + event.getOrderId());
        System.out.println("Customer Email: " + event.getCustomerEmail());
        System.out.println("Total Amount: " + event.getTotalAmount());
        System.out.println("Status: " + event.getStatus());
        System.out.println("Confirmed At: " + event.getConfirmedAt());
        System.out.println("=================================");

        processingService.processOrderConfirmation(event);
    }
}