package com.ecommerce.saga.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.saga.entity.OrderSaga;
import com.ecommerce.saga.entity.SagaStatus;
import com.ecommerce.saga.repository.OrderSagaRepository;

@Service
public class SagaClaimTransactionService {

    private final OrderSagaRepository sagaRepository;

    public SagaClaimTransactionService(
            OrderSagaRepository sagaRepository) {
        this.sagaRepository = sagaRepository;
    }

    @Transactional
    public boolean claimSaga(Long orderId, Long paymentId) {

        Optional<OrderSaga> existing =
                sagaRepository.findByOrderIdForUpdate(orderId);

        OrderSaga saga;

        if (existing.isPresent()) {
            saga = existing.get();
        }
        else {
            saga = new OrderSaga();
            saga.setOrderId(orderId);
            saga.setPaymentId(paymentId);
            saga.setStatus(SagaStatus.STARTED);
        }

        if (saga.getStatus() == SagaStatus.COMPLETED
                || saga.getStatus() == SagaStatus.REFUND_PENDING
                || saga.getStatus() == SagaStatus.COMPENSATED
                || saga.getStatus() == SagaStatus.FAILED) {
            return false;
        }

        if (saga.isProcessing()) {
            return false;
        }

        saga.setProcessing(true);

        // Flush immediately to detect a concurrent insert conflict.
        sagaRepository.saveAndFlush(saga);

        return true;
    }
}