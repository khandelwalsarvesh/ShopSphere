
package com.ecommerce.notification.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ecommerce.notification.entity.NotificationEmailLog;

@Repository
public interface NotificationEmailLogRepository
        extends JpaRepository<NotificationEmailLog, Long> {

    Optional<NotificationEmailLog> findByOrderId(Long orderId);
}