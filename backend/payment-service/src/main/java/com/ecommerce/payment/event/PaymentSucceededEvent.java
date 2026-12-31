
package com.ecommerce.payment.event;

import java.math.BigDecimal;

public class PaymentSucceededEvent {

    private Long orderId;
    private Long paymentId;
    private String customerEmail;
    private BigDecimal amount;

    public PaymentSucceededEvent() {
    }

    public PaymentSucceededEvent(
            Long orderId,
            Long paymentId,
            String customerEmail,
            BigDecimal amount) {

        this.orderId = orderId;
        this.paymentId = paymentId;
        this.customerEmail = customerEmail;
        this.amount = amount;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}