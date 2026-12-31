package com.ecommerce.payment.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.ecommerce.payment.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);

    List<Payment> findByCustomerEmail(String customerEmail);

    Optional<Payment> findByRazorpayPaymentId(String razorpayPaymentId);
}