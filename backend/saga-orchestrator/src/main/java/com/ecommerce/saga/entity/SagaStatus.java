package com.ecommerce.saga.entity;

public enum SagaStatus {

    STARTED,

    INVENTORY_RESERVED,

    ORDER_CONFIRMED,

    COMPLETED,

    COMPENSATING,

    REFUND_PENDING,

    COMPENSATED,

    FAILED
}