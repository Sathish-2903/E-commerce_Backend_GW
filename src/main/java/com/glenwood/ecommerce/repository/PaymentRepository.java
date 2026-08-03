package com.glenwood.ecommerce.repository;

import com.glenwood.ecommerce.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository for Payment entity.
 * Provides CRUD operations and lookup by order.
 */
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Retrieves the payment associated with a specific order.
     * Used for viewing payment details and validating one-payment-per-order.
     */
    Optional<Payment> findByOrder_OrderId(Long orderId);

    /**
     * Checks whether a payment already exists for a given order.
     * Used to prevent duplicate payments on the same order.
     */
    boolean existsByOrder_OrderId(Long orderId);
}
