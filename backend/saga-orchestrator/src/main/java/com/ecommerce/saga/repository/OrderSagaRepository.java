
package com.ecommerce.saga.repository;

import com.ecommerce.saga.entity.OrderSaga;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderSagaRepository
        extends JpaRepository<OrderSaga, Long> {

    Optional<OrderSaga> findByOrderId(Long orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s FROM OrderSaga s
        WHERE s.orderId = :orderId
    """)
    Optional<OrderSaga> findByOrderIdForUpdate(
            @Param("orderId") Long orderId
    );
}
