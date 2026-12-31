package com.ecommerce.payment.service;

import java.math.BigDecimal;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.payment.client.OrderClient;
import com.ecommerce.payment.dto.CreatePaymentRequest;
import com.ecommerce.payment.dto.CreatePaymentResponse;
import com.ecommerce.payment.dto.OrderDetailsResponse;
import com.ecommerce.payment.dto.VerifyPaymentRequest;
import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.entity.PaymentStatus;
import com.ecommerce.payment.repository.PaymentRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.Order;
import org.json.JSONObject;
import com.razorpay.Utils;
import org.springframework.context.ApplicationEventPublisher;

import com.ecommerce.payment.event.PaymentSucceededEvent;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderClient orderClient;
    private final RazorpayClient razorpayClient;
    private final String razorpayKeyId;
    private final String razorpayKeySecret;
    private final ApplicationEventPublisher eventPublisher;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderClient orderClient,
            RazorpayClient razorpayClient,
            ApplicationEventPublisher eventPublisher,
            @Value("${razorpay.key-id}") String razorpayKeyId,
            @Value("${razorpay.key-secret}") String razorpayKeySecret) {

        this.paymentRepository = paymentRepository;
        this.orderClient = orderClient;
        this.razorpayClient = razorpayClient;
        this.eventPublisher = eventPublisher;
        this.razorpayKeyId = razorpayKeyId;
        this.razorpayKeySecret = razorpayKeySecret;
    }

    @Transactional
    public CreatePaymentResponse createPayment(
            CreatePaymentRequest request,
            String authorizationHeader) throws Exception {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String customerEmail = authentication.getName();

        // 1. Fetch order details from Order Service
        OrderDetailsResponse order = orderClient.getOrderById(
                request.getOrderId(),
                authorizationHeader
        );

        // 2. Verify order ownership
        if ( !customerEmail.equals(order.getCustomerEmail()) ) {
            throw new RuntimeException("You cannot pay for another customer's order");
        }

        // 3. Verify order status
        if ( !"PENDING".equals(order.getStatus()) ) {
            throw new RuntimeException("Order is not available for payment");
        }

        // 4. Get the trusted order amount
        BigDecimal amount = order.getTotalAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid order amount");
        }

        // 5. Convert rupees to paise
        long amountInPaise = amount
                .movePointRight(2)
                .longValueExact();

        // 6. Create Razorpay order
        JSONObject options = new JSONObject();

        options.put("amount", amountInPaise);
        options.put("currency", "INR");
        options.put("receipt", "order_" + order.getOrderId());

        Order razorpayOrder = razorpayClient.orders.create(options);

        String razorpayOrderId = razorpayOrder.get("id");

        // 7. Save payment record in our database
        Payment payment = new Payment();

        payment.setOrderId(order.getOrderId());
        payment.setCustomerEmail(customerEmail);
        payment.setAmount(amount);
        payment.setCurrency("INR");
        payment.setRazorpayOrderId(razorpayOrderId);

        paymentRepository.save(payment);

        // 8. Prepare response
        CreatePaymentResponse response = new CreatePaymentResponse();

        response.setPaymentId(payment.getId());
        response.setOrderId(order.getOrderId());
        response.setAmount(amount);
        response.setCurrency("INR");
        response.setRazorpayOrderId(razorpayOrderId);
        response.setRazorpayKeyId(razorpayKeyId);

        return response;
    }
    @Transactional
    public void verifyPayment(VerifyPaymentRequest request) throws Exception {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String customerEmail = authentication.getName();

        // Find the payment using the Razorpay order ID
        Payment payment = paymentRepository
                .findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() ->
                        new RuntimeException("Payment record not found"));

        // Verify payment ownership
        if (!customerEmail.equals(payment.getCustomerEmail())) {
            throw new RuntimeException("Unauthorized payment verification");
        }

        // Prevent duplicate verification
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            throw new RuntimeException("Payment is already verified");
        }

        // Verify the submitted order ID against our database record
        if (!payment.getRazorpayOrderId()
                .equals(request.getRazorpayOrderId())) {
            throw new RuntimeException("Invalid Razorpay order ID");
        }

        JSONObject options = new JSONObject();

        options.put("razorpay_order_id", payment.getRazorpayOrderId());
        options.put("razorpay_payment_id", request.getRazorpayPaymentId());
        options.put("razorpay_signature", request.getRazorpaySignature());

        boolean isValid = Utils.verifyPaymentSignature(
                options,
                razorpayKeySecret
        );

        if (!isValid) {
            throw new RuntimeException("Invalid payment signature");
        }

        // Signature verified successfully
        payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
        payment.setStatus(PaymentStatus.SUCCESS);

        paymentRepository.save(payment);

        // Publish payment success event
        PaymentSucceededEvent event = new PaymentSucceededEvent(
                payment.getOrderId(),
                payment.getId(),
                payment.getCustomerEmail(),
                payment.getAmount()
        );

        eventPublisher.publishEvent(event);
    }
}