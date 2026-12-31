
package com.ecommerce.order.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderConfirmedEvent {

    private Long orderId;
    private String customerEmail;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime confirmedAt;

    public OrderConfirmedEvent() {
    }

    public OrderConfirmedEvent(
            Long orderId,
            String customerEmail,
            BigDecimal totalAmount,
            String status,
            LocalDateTime confirmedAt) {

        this.orderId = orderId;
        this.customerEmail = customerEmail;
        this.totalAmount = totalAmount;
        this.status = status;
        this.confirmedAt = confirmedAt;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(LocalDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
    }
}
