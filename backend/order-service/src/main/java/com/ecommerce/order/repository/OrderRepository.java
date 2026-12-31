
package com.ecommerce.order.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.ecommerce.order.entity.Order;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerEmail(String customerEmail);

    Optional<Order> findByIdAndCustomerEmail(Long id, String customerEmail);

}
