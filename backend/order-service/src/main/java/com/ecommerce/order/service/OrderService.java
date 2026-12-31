
package com.ecommerce.order.service;

import org.springframework.stereotype.Service;

import com.ecommerce.order.client.ProductClient;
import com.ecommerce.order.repository.OrderRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.dto.ProductResponse;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderItem;
import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.event.OrderConfirmedEvent;

import java.util.stream.Collectors;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

        private final OrderRepository orderRepository;
        private final ProductClient productClient;
        private final ApplicationEventPublisher eventPublisher;

        public OrderService(
                OrderRepository orderRepository,
                ProductClient productClient,
                ApplicationEventPublisher eventPublisher) {

        this.orderRepository = orderRepository;
        this.productClient = productClient;
        this.eventPublisher = eventPublisher;
        }

    @Transactional
    public OrderResponse createOrder(
            CreateOrderRequest request,
            String authorizationHeader) {

        // 1. Identify the logged-in customer
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String customerEmail = authentication.getName();

        // 2. Create a new order
        Order order = new Order();
        order.setCustomerEmail(customerEmail);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // 3. Process each requested product
        for (CreateOrderRequest.OrderItemRequest itemRequest : request.getItems()) {

            ProductResponse product = productClient.getProductById(
                    itemRequest.getProductId(),
                    authorizationHeader
            );

            // 4. Check available stock
            if (product.getStock() < itemRequest.getQuantity()) {
                throw new IllegalArgumentException(
                        "Insufficient stock for product ID: " + product.getId()
                );
            }

            // 5. Calculate item total
            BigDecimal itemTotal = product.getPrice().multiply(
                    BigDecimal.valueOf(itemRequest.getQuantity())
            );

            totalAmount = totalAmount.add(itemTotal);

            // 6. Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPrice(product.getPrice());

            order.addOrderItem(orderItem);
        }

        // 7. Set final order amount
        order.setTotalAmount(totalAmount);

        // 8. Save order and its items
        Order savedOrder = orderRepository.save(order);

        // 9. Convert entity into response DTO
        return mapToOrderResponse(savedOrder);
    }

    public List<OrderResponse> getOrdersForCurrentUser() {

    Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

    String email = authentication.getName();

    boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));

    List<Order> orders;

    if (isAdmin) {
        orders = orderRepository.findAll();
    } 
    else {
        orders = orderRepository.findByCustomerEmail(email);
    }

    return orders.stream()
            .map(this::mapToOrderResponse)
            .collect(Collectors.toList());
    }

    public OrderResponse getOrderById(Long orderId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        Order order;

        if (isAdmin) {
            order = orderRepository.findById(orderId)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Order not found"
                            ));
        } 
        else {
            order = orderRepository
                    .findByIdAndCustomerEmail(orderId, email)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Order not found"
                            ));
        }

        return mapToOrderResponse(order);
    }
    private OrderResponse mapToOrderResponse(Order order) {

        OrderResponse response = new OrderResponse();

        response.setOrderId(order.getId());
        response.setCustomerEmail(order.getCustomerEmail());
        response.setStatus(order.getStatus());
        response.setTotalAmount(order.getTotalAmount());
        response.setCreatedAt(order.getCreatedAt());

        response.setItems(
            order.getOrderItems().stream()
                .map(item -> {
                    OrderResponse.OrderItemResponse itemResponse =
                            new OrderResponse.OrderItemResponse();

                    itemResponse.setProductId(item.getProductId());
                    itemResponse.setQuantity(item.getQuantity());
                    itemResponse.setPrice(item.getPrice());

                    return itemResponse;
                })
                .collect(Collectors.toList())
        );

        return response;
        }
        @Transactional
        public void confirmOrderAfterPayment(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        // Already confirmed: don't deduct stock again
        if (order.getStatus() == OrderStatus.CONFIRMED) {
                return;
        }

        if (order.getStatus() != OrderStatus.PENDING) {
                throw new IllegalStateException(
                        "Only pending orders can be confirmed"
                );
        }

        // Deduct stock for every product in the order
        for (OrderItem item : order.getOrderItems()) {

                productClient.deductStock(
                        order.getId(),
                        item.getProductId(),
                        item.getQuantity()
                );
        }

        // Confirm only after all stock deductions succeed
        order.setStatus(OrderStatus.CONFIRMED);

        orderRepository.save(order);
        
        eventPublisher.publishEvent(
                new OrderConfirmedEvent(
                        order.getId(),
                        order.getCustomerEmail(),
                        order.getTotalAmount(),
                        order.getStatus().name(),
                        LocalDateTime.now()
                )
        );
        }
        @Transactional
        public void confirmOrderAfterSaga(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        // Idempotency: avoid publishing duplicate confirmation events
        if (order.getStatus() == OrderStatus.CONFIRMED) {
                return;
        }

        if (order.getStatus() != OrderStatus.PENDING) {
                throw new IllegalStateException(
                        "Only pending orders can be confirmed through Saga"
                );
        }

        // Inventory was already reserved by Saga Orchestrator.
        // Do NOT deduct stock again.

        order.setStatus(OrderStatus.CONFIRMED);

        orderRepository.save(order);

        // Publish event after successful order confirmation.
        eventPublisher.publishEvent(
                new OrderConfirmedEvent(
                        order.getId(),
                        order.getCustomerEmail(),
                        order.getTotalAmount(),
                        order.getStatus().name(),
                        LocalDateTime.now()
                )
        );

        System.out.println(
                "Order confirmed through Saga. Order ID: " + orderId
        );
        }
        @Transactional(readOnly = true)
        public OrderResponse getOrderDetailsForSaga(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        return mapToOrderResponse(order);
        }
}