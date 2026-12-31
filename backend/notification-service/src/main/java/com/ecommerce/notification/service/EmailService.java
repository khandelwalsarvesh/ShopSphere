
package com.ecommerce.notification.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOrderConfirmationEmail(
            String customerEmail,
            Long orderId,
            String totalAmount) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(customerEmail);
        message.setSubject("Your Order Has Been Confirmed!");

        message.setText(
            "Hello,\n\n" +
            "Great news! Your order has been confirmed.\n\n" +
            "Order ID: " + orderId + "\n" +
            "Total Amount: INR " + totalAmount + "\n\n" +
            "Thank you for shopping with us!\n\n" +
            "Regards,\n" +
            "E-Commerce Team"
        );

        mailSender.send(message);

        System.out.println("Order confirmation email sent to: " + customerEmail);
    }
}