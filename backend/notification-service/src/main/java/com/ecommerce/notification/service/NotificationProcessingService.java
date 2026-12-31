
package com.ecommerce.notification.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.notification.entity.NotificationEmailLog;
import com.ecommerce.notification.event.OrderConfirmedEvent;
import com.ecommerce.notification.repository.NotificationEmailLogRepository;

@Service
public class NotificationProcessingService {

    private final NotificationEmailLogRepository repository;
    private final EmailService emailService;

    public NotificationProcessingService(
            NotificationEmailLogRepository repository,
            EmailService emailService) {
        this.repository = repository;
        this.emailService = emailService;
    }

    @Transactional
    public void processOrderConfirmation(OrderConfirmedEvent event) {

        // Step 1: Check whether this order was already processed
        var existingLog = repository.findByOrderId(event.getOrderId());

        if (existingLog.isPresent()
                && "SENT".equals(existingLog.get().getStatus())) {

            System.out.println(
                "Duplicate event detected. Skipping email for Order ID: "
                + event.getOrderId()
            );
            return;
        }

        // Step 2: Create a processing record if one doesn't exist
        NotificationEmailLog log = existingLog.orElseGet(() -> {
            NotificationEmailLog newLog = new NotificationEmailLog();
            newLog.setOrderId(event.getOrderId());
            newLog.setStatus("PROCESSING");
            return newLog;
        });

        repository.saveAndFlush(log);

        // Step 3: Send the email
        emailService.sendOrderConfirmationEmail(
            event.getCustomerEmail(),
            event.getOrderId(),
            event.getTotalAmount().toString()
        );

        // Step 4: Mark notification as successfully sent
        log.setStatus("SENT");
        repository.save(log);

        System.out.println(
            "Notification processing completed for Order ID: "
            + event.getOrderId()
        );
    }
}