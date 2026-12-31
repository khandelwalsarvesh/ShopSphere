package com.ecommerce.product.service;

import com.ecommerce.product.entity.InventoryReservation;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.entity.ReservationStatus;
import com.ecommerce.product.entity.StockDeduction;
import com.ecommerce.product.repository.InventoryReservationRepository;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.product.repository.StockDeductionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final StockDeductionRepository stockDeductionRepository;
    private final InventoryReservationRepository reservationRepository;

    public ProductService(
            ProductRepository productRepository,
            StockDeductionRepository stockDeductionRepository,
            InventoryReservationRepository reservationRepository) {

        this.productRepository = productRepository;
        this.stockDeductionRepository = stockDeductionRepository;
        this.reservationRepository = reservationRepository;
    }

    // Create a product
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    // Get all products
    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    // Get product by ID
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    // Update product
    public Product updateProduct(Long id, Product updatedProduct) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Product not found with ID: " + id
                ));

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setStock(updatedProduct.getStock());
        existingProduct.setCategory(updatedProduct.getCategory());

        return productRepository.save(existingProduct);
    }

    // Delete product
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    @Transactional
    public void deductStock(
            Long orderId,
            Long productId,
            Integer quantity) {

        // Step 1: Check whether this order already deducted stock
        var existingDeduction =
                stockDeductionRepository.findByOrderIdAndProductId(
                        orderId, productId);

        if (existingDeduction.isPresent()) {

            // Same request can safely be retried
            if (!existingDeduction.get().getQuantity().equals(quantity)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock was already deducted with a different quantity"
                );
            }

            return;
        }

        // Step 2: Create the deduction record
        StockDeduction deduction = new StockDeduction();
        deduction.setOrderId(orderId);
        deduction.setProductId(productId);
        deduction.setQuantity(quantity);

        stockDeductionRepository.saveAndFlush(deduction);

        // Step 3: Atomically deduct stock
        int updatedRows =
                productRepository.deductStock(productId, quantity);

        if (updatedRows == 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product not found or insufficient stock"
            );
        }
    }
    @Transactional
    public void reserveStock(Long orderId, Long productId, Integer quantity) {

        // 1. Check whether this order already has a reservation
        var existingReservation =
                reservationRepository.findByOrderIdAndProductIdForUpdate(
                        orderId, productId
                );

        if (existingReservation.isPresent()) {

            InventoryReservation reservation = existingReservation.get();

            if (!reservation.getQuantity().equals(quantity)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Reservation already exists with a different quantity"
                );
            }

            if (reservation.getStatus() == ReservationStatus.RESERVED
                    || reservation.getStatus() == ReservationStatus.COMMITTED) {
                return;
            }

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A released reservation cannot be reserved again"
            );
        }

        // 2. Create a new reservation
        InventoryReservation reservation = new InventoryReservation();
        reservation.setOrderId(orderId);
        reservation.setProductId(productId);
        reservation.setQuantity(quantity);
        reservation.setStatus(ReservationStatus.RESERVED);

        // 3. Save reservation before deducting stock
        reservationRepository.saveAndFlush(reservation);

        // 4. Atomically deduct available stock
        int updatedRows = productRepository.deductStock(productId, quantity);

        if (updatedRows == 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product not found or insufficient stock"
            );
        }

        System.out.println(
                "Inventory reserved. Order ID: " + orderId
                        + ", Product ID: " + productId
                        + ", Quantity: " + quantity
        );
    }
    @Transactional
    public void commitReservation(Long orderId, Long productId) {

        InventoryReservation reservation =
                reservationRepository.findByOrderIdAndProductIdForUpdate(
                        orderId, productId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inventory reservation not found"
                ));

        if (reservation.getStatus() == ReservationStatus.COMMITTED) {
            System.out.println("Reservation already committed.");
            return;
        }

        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Released reservation cannot be committed"
            );
        }

        reservation.setStatus(ReservationStatus.COMMITTED);

        reservationRepository.save(reservation);

        System.out.println(
                "Inventory reservation committed. Order ID: " + orderId
                        + ", Product ID: " + productId
        );
    }
    @Transactional
    public void releaseReservation(Long orderId, Long productId) {

        InventoryReservation reservation =
                reservationRepository.findByOrderIdAndProductIdForUpdate(
                        orderId, productId
                ).orElse(null);

        // No reservation exists: nothing to restore
        if (reservation == null) {
            System.out.println(
                    "No reservation found. Nothing to release. Order ID: "
                            + orderId + ", Product ID: " + productId
            );
            return;
        }

        // Already released: don't restore stock again
        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            System.out.println("Reservation already released.");
            return;
        }

        // A committed reservation cannot be released
        if (reservation.getStatus() == ReservationStatus.COMMITTED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Committed reservation cannot be released"
            );
        }

        // Restore reserved stock
        int updatedRows = productRepository.restoreStock(
                productId,
                reservation.getQuantity()
        );

        if (updatedRows == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found while restoring stock"
            );
        }

        // Mark reservation as released
        reservation.setStatus(ReservationStatus.RELEASED);

        reservationRepository.save(reservation);

        System.out.println(
                "Inventory reservation released. Order ID: " + orderId
                        + ", Product ID: " + productId
                        + ", Restored quantity: " + reservation.getQuantity()
        );
    }
    @Transactional
    public void releaseAllReservations(Long orderId) {

        // 1. Fetch and lock all reservations for this order
        var reservations =
                reservationRepository.findAllByOrderIdForUpdate(orderId);

        // 2. Nothing to release
        if (reservations.isEmpty()) {
            System.out.println(
                    "No inventory reservations found for order: " + orderId
            );
            return;
        }

        // 3. Validate all reservations before restoring any stock
        for (InventoryReservation reservation : reservations) {

            if (reservation.getStatus() == ReservationStatus.COMMITTED) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Cannot compensate order because a reservation is already committed. "
                                + "Product ID: " + reservation.getProductId()
                );
            }
        }

        // 4. Restore stock for every RESERVED reservation
        for (InventoryReservation reservation : reservations) {

            if (reservation.getStatus() == ReservationStatus.RELEASED) {
                continue;
            }

            int updatedRows = productRepository.restoreStock(
                    reservation.getProductId(),
                    reservation.getQuantity()
            );

            if (updatedRows == 0) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found while restoring stock. Product ID: "
                                + reservation.getProductId()
                );
            }

            reservation.setStatus(ReservationStatus.RELEASED);
        }

        // 5. Persist all status changes
        reservationRepository.saveAll(reservations);

        System.out.println(
                "All inventory reservations released for order: " + orderId
        );
    }
    @Transactional
    public void commitAllReservations(Long orderId) {

        // 1. Fetch and lock all reservations
        var reservations =
                reservationRepository.findAllByOrderIdForUpdate(orderId);

        if (reservations.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No inventory reservations found for order: " + orderId
            );
        }

        // 2. Validate all reservations before committing any
        for (InventoryReservation reservation : reservations) {

            if (reservation.getStatus() == ReservationStatus.RELEASED) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Cannot commit a released reservation. Product ID: "
                                + reservation.getProductId()
                );
            }
        }

        // 3. Commit every reservation
        for (InventoryReservation reservation : reservations) {
            reservation.setStatus(ReservationStatus.COMMITTED);
        }

        // 4. Save all changes together
        reservationRepository.saveAll(reservations);

        System.out.println(
                "All inventory reservations committed for order: " + orderId
        );
    }
}
