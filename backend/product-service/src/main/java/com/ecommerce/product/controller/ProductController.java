package com.ecommerce.product.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import com.ecommerce.product.service.ProductService;
import com.ecommerce.product.dto.DeductStockRequest;
import com.ecommerce.product.dto.ReserveInventoryRequest;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.server.ResponseStatusException;



@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    private final ProductService productService;
    private final String internalServiceToken;

    public ProductController(
            ProductService productService,
            @Value("${internal.service.token}") String internalServiceToken) {

        this.productService = productService;
        this.internalServiceToken = internalServiceToken;
    }

    // Get All Products
    @GetMapping
    public ResponseEntity<Page<Product>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(productService.getAllProducts(pageable));
    }
    
    // Get Product By ID
    @GetMapping("/{id}")
    public ResponseEntity<Product> findProductbyId(@PathVariable Long id){
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Create Product
    @PostMapping
    public ResponseEntity<Product> createProduct( @Valid @RequestBody Product product) {
        
        Product savedProduct  = productService.createProduct(product);
        return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    }

    // Update Product
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody Product product) {

        Product updatedProduct = productService.updateProduct(id, product);

        return ResponseEntity.ok(updatedProduct);
    }

    // Delete Product
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/{id}/stock/deduct")
    public ResponseEntity<String> deductStock(
            @PathVariable Long id,
            @RequestHeader("X-Internal-Service-Token") String serviceToken,
            @Valid @RequestBody DeductStockRequest request) {

        boolean validToken = MessageDigest.isEqual(
                internalServiceToken.getBytes(StandardCharsets.UTF_8),
                serviceToken.getBytes(StandardCharsets.UTF_8)
        );

        if (!validToken) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid internal service token"
            );
        }

        productService.deductStock(
                request.getOrderId(),
                id,
                request.getQuantity()
        );

        return ResponseEntity.ok("Product stock deducted successfully");
    }
    @PostMapping("/inventory/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public String reserveInventory(
            @RequestHeader("X-Internal-Service-Token") String serviceToken,
            @Valid @RequestBody ReserveInventoryRequest request) {

        validateInternalToken(serviceToken);

        productService.reserveStock(
                request.getOrderId(),
                request.getProductId(),
                request.getQuantity()
        );

        return "Inventory reserved successfully";
    }

    @PatchMapping("/inventory/reservations/{orderId}/{productId}/commit")
    public String commitInventoryReservation(
            @RequestHeader("X-Internal-Service-Token") String serviceToken,
            @PathVariable Long orderId,
            @PathVariable Long productId) {

        validateInternalToken(serviceToken);

        productService.commitReservation(orderId, productId);

        return "Inventory reservation committed successfully";
    }
    
    @PatchMapping("/inventory/reservations/{orderId}/{productId}/release")
    public String releaseInventoryReservation(
            @RequestHeader("X-Internal-Service-Token") String serviceToken,
            @PathVariable Long orderId,
            @PathVariable Long productId) {

        validateInternalToken(serviceToken);

        productService.releaseReservation(orderId, productId);

        return "Inventory reservation released successfully";
    }
    
    private void validateInternalToken(String serviceToken) {

        boolean validToken = MessageDigest.isEqual(
                internalServiceToken.getBytes(StandardCharsets.UTF_8),
                serviceToken.getBytes(StandardCharsets.UTF_8)
        );

        if (!validToken) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid internal service token"
            );
        }
    }

    @PatchMapping("/inventory/reservations/{orderId}/release")
    public ResponseEntity<String> releaseAllReservations(
            @PathVariable Long orderId,
            @RequestHeader("X-Internal-Service-Token") String internalToken) {

        validateInternalToken(internalToken);

        productService.releaseAllReservations(orderId);

        return ResponseEntity.ok(
                "All inventory reservations released for order: " + orderId
        );
    }
    @PatchMapping("/inventory/reservations/{orderId}/commit")
    public ResponseEntity<String> commitAllReservations(
            @PathVariable Long orderId,
            @RequestHeader("X-Internal-Service-Token") String internalToken) {

        validateInternalToken(internalToken);

        productService.commitAllReservations(orderId);

        return ResponseEntity.ok(
                "All inventory reservations committed for order: " + orderId
        );
    }
}
