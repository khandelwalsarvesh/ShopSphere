
package com.ecommerce.order.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.ecommerce.order.event.OrderConfirmedEvent;

@Service
public class OrderKafkaProducer {

    private static final String TOPIC = "order-confirmed";

    private final KafkaTemplate<String, OrderConfirmedEvent> kafkaTemplate;

    public OrderKafkaProducer(
            KafkaTemplate<String, OrderConfirmedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishOrderConfirmed(OrderConfirmedEvent event) {

        kafkaTemplate.send(
                TOPIC,
                event.getOrderId().toString(),
                event
        ).whenComplete((result, exception) -> {

            if (exception == null) {
                System.out.println(
                        "Order confirmation event published successfully. Order ID: "
                                + event.getOrderId()
                );
            } else {
                System.err.println(
                        "Failed to publish order confirmation event. Order ID: "
                                + event.getOrderId()
                );
                exception.printStackTrace();
            }
        });
    }
}
