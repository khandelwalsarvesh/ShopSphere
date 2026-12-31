
package com.ecommerce.saga.service;

import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.saga.entity.OrderSaga;
import com.ecommerce.saga.entity.SagaStatus;
import com.ecommerce.saga.repository.OrderSagaRepository;

@Service
public class SagaProcessingService {

    private final OrderSagaRepository sagaRepository;
    private final SagaClaimTransactionService claimTransactionService;

    public SagaProcessingService(
            OrderSagaRepository sagaRepository,
            SagaClaimTransactionService claimTransactionService) {

        this.sagaRepository = sagaRepository;
        this.claimTransactionService = claimTransactionService;
    }

    public boolean claimSaga(Long orderId, Long paymentId) {

        try {
            return claimTransactionService.claimSaga(orderId, paymentId);

        } catch (DataIntegrityViolationException exception) {

            // Another request may have inserted the same Saga first.
            Optional<OrderSaga> existing =
                    sagaRepository.findByOrderId(orderId);

            if (existing.isPresent()) {

                OrderSaga saga = existing.get();

                if (saga.isProcessing()
                        || saga.getStatus() == SagaStatus.COMPLETED
                        || saga.getStatus() == SagaStatus.REFUND_PENDING
                        || saga.getStatus() == SagaStatus.COMPENSATED
                        || saga.getStatus() == SagaStatus.FAILED) {

                    System.out.println(
                            "Concurrent Saga creation detected. Skipping duplicate: "
                                    + orderId);

                    return false;
                }
            }

            // Do not hide unexpected database errors.
            throw exception;
        }
    }

    @Transactional
    public void releaseClaim(Long orderId) {

        OrderSaga saga = sagaRepository.findByOrderIdForUpdate(orderId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Saga not found: " + orderId));

        saga.setProcessing(false);
        sagaRepository.save(saga);
    }
}