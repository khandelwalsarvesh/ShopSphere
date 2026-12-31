
package com.ecommerce.payment.producer;

import com.ecommerce.payment.event.PaymentSucceededEvent;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class PaymentKafkaProducer {

    private static final String TOPIC = "payment-succeeded";

    private final KafkaTemplate<String, PaymentSucceededEvent> kafkaTemplate;

    public PaymentKafkaProducer(
            KafkaTemplate<String, PaymentSucceededEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @TransactionalEventListener(
        phase = TransactionPhase.AFTER_COMMIT
    )
    public void publishPaymentSucceeded(PaymentSucceededEvent event) {

        kafkaTemplate.send(
                TOPIC,
                event.getOrderId().toString(),
                event
        ).whenComplete((result, exception) -> {

            if (exception == null) {
                System.out.println(
                    "Payment success event published. Order ID: "
                    + event.getOrderId()
                );
            } else {
                System.err.println(
                    "Failed to publish payment event. Order ID: "
                    + event.getOrderId()
                );
                exception.printStackTrace();
            }
        });
    }
}