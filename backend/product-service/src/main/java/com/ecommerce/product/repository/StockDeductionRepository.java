package com.ecommerce.product.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ecommerce.product.entity.StockDeduction;

@Repository
public interface StockDeductionRepository
        extends JpaRepository<StockDeduction, Long> {

    Optional<StockDeduction> findByOrderIdAndProductId(
            Long orderId,
            Long productId
    );
}