package com.ecommerce.saga.service;

import com.ecommerce.saga.client.OrderClient;
import com.ecommerce.saga.client.ProductClient;
import com.ecommerce.saga.dto.OrderResponse;
import com.ecommerce.saga.dto.OrderItemResponse;
import com.ecommerce.saga.entity.OrderSaga;
import com.ecommerce.saga.entity.SagaStatus;
import com.ecommerce.saga.repository.OrderSagaRepository;

import org.springframework.stereotype.Service;

@Service
public class SagaOrchestratorService {

    private final OrderSagaRepository sagaRepository;
    private final OrderClient orderClient;
    private final ProductClient productClient;
    private final SagaProcessingService processingService;

    public SagaOrchestratorService(
            OrderSagaRepository sagaRepository,
            OrderClient orderClient,
            ProductClient productClient,
            SagaProcessingService processingService) {

        this.sagaRepository = sagaRepository;
        this.orderClient = orderClient;
        this.productClient = productClient;
        this.processingService = processingService;
    }

    // Entry point for payment events and manual Saga execution
    public void startSaga(Long orderId, Long paymentId) {

        System.out.println("Attempting to claim Saga for Order ID: " + orderId);

        boolean claimed = processingService.claimSaga(orderId, paymentId);

        System.out.println("Saga claim result: " + claimed);

        if (!claimed) {
            System.out.println(
                    "Saga already completed or currently processing: " + orderId
            );
            return;
        }

        try {
            executeSaga(orderId);
        } finally {
            processingService.releaseClaim(orderId);
        }
    }

    // Executes the actual Saga workflow
    private void executeSaga(Long orderId) {

        OrderSaga saga = sagaRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new IllegalStateException("Saga not found: " + orderId));

        // Step 1: Already completed
        if (saga.getStatus() == SagaStatus.COMPLETED) {
            System.out.println("Saga already completed: " + orderId);
            return;
        }

        // Step 2: Handle compensation state
        if (saga.getStatus() == SagaStatus.COMPENSATING) {
            compensateInventory(saga);
            return;
        }

        // Step 3: Stop if refund or manual recovery is pending
        if (saga.getStatus() == SagaStatus.REFUND_PENDING
                || saga.getStatus() == SagaStatus.COMPENSATED
                || saga.getStatus() == SagaStatus.FAILED) {

            System.out.println(
                    "Saga requires refund or manual recovery. Status: "
                            + saga.getStatus()
            );
            return;
        }

        // Step 4: Fetch order details
        OrderResponse order = orderClient.getOrderDetails(orderId);

        // Step 5: Reserve inventory
        if (saga.getStatus() == SagaStatus.STARTED) {

            System.out.println(
                    "Starting inventory reservation for Order ID: " + orderId
            );

            try {
                for (OrderItemResponse item : order.getItems()) {

                    productClient.reserveStock(
                            orderId,
                            item.getProductId(),
                            item.getQuantity()
                    );

                    System.out.println(
                            "Inventory reserved for Product ID: "
                                    + item.getProductId()
                    );
                }

                saga.setStatus(SagaStatus.INVENTORY_RESERVED);
                sagaRepository.save(saga);

            } catch (RuntimeException exception) {

                saga.setFailureReason(shorten(exception.getMessage()));
                saga.setStatus(SagaStatus.COMPENSATING);
                sagaRepository.save(saga);

                compensateInventory(saga);
                return;
            }
        }

        // Step 6: Confirm order
        if (saga.getStatus() == SagaStatus.INVENTORY_RESERVED) {

            orderClient.confirmOrderThroughSaga(orderId);

            saga.setStatus(SagaStatus.ORDER_CONFIRMED);
            sagaRepository.save(saga);

            System.out.println(
                    "Order confirmed through Saga: " + orderId
            );
        }

        // Step 7: Commit all inventory reservations
        if (saga.getStatus() == SagaStatus.ORDER_CONFIRMED) {

            productClient.commitAllReservations(orderId);

            saga.setStatus(SagaStatus.COMPLETED);
            sagaRepository.save(saga);

            System.out.println(
                    "Saga completed successfully for Order ID: " + orderId
            );
        }
    }

    // Inventory compensation
    private void compensateInventory(OrderSaga saga) {

        Long orderId = saga.getOrderId();

        System.out.println(
                "Starting inventory compensation for Order ID: " + orderId
        );

        try {

            productClient.releaseAllReservations(orderId);

            saga.setStatus(SagaStatus.REFUND_PENDING);
            sagaRepository.save(saga);

            System.out.println(
                    "Inventory released. Refund pending for Order ID: "
                            + orderId
            );

        } catch (RuntimeException exception) {

            saga.setFailureReason(
                    shorten("Inventory compensation failed: "
                            + exception.getMessage())
            );

            saga.setStatus(SagaStatus.COMPENSATING);
            sagaRepository.save(saga);

            throw new IllegalStateException(
                    "Inventory compensation failed for order: " + orderId,
                    exception
            );
        }
    }

    private String shorten(String message) {

        if (message == null || message.isBlank()) {
            return "Unknown Saga failure";
        }

        return message.length() > 500
                ? message.substring(0, 500)
                : message;
    }
}