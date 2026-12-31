package com.ecommerce.product.repository;

import com.ecommerce.product.entity.InventoryReservation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryReservationRepository
        extends JpaRepository<InventoryReservation, Long> {

    Optional<InventoryReservation> findByOrderIdAndProductId(
            Long orderId,
            Long productId
    );

    List<InventoryReservation> findAllByOrderId(Long orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r FROM InventoryReservation r
        WHERE r.orderId = :orderId
        AND r.productId = :productId
    """)
    Optional<InventoryReservation> findByOrderIdAndProductIdForUpdate(
            @Param("orderId") Long orderId,
            @Param("productId") Long productId
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r FROM InventoryReservation r
        WHERE r.orderId = :orderId
        ORDER BY r.id
    """)
    List<InventoryReservation> findAllByOrderIdForUpdate(
            @Param("orderId") Long orderId
    );
}