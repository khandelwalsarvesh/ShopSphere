package com.ecommerce.payment.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.ecommerce.payment.dto.CreatePaymentRequest;
import com.ecommerce.payment.dto.CreatePaymentResponse;
import com.ecommerce.payment.service.PaymentService;
import com.ecommerce.payment.dto.VerifyPaymentRequest;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create")
    public ResponseEntity<CreatePaymentResponse> createPayment(
            @Valid @RequestBody CreatePaymentRequest request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader)
            throws Exception {

        CreatePaymentResponse response = paymentService.createPayment(
                request,
                authorizationHeader
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(
            @Valid @RequestBody VerifyPaymentRequest request) throws Exception {

        paymentService.verifyPayment(request);

        return ResponseEntity.ok("Payment verified successfully");
    }
}