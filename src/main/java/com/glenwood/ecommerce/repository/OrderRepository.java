package com.glenwood.ecommerce.repository;

import com.glenwood.ecommerce.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for Order entity.
 * Provides CRUD operations and lookup by user for order history.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Retrieves the complete order history for a given user,
     * most recent orders first.
     */
    List<Order> findByUser_UserIdOrderByOrderDateDesc(Long userId);

    /**
     * Checks whether a user has a pending (unconfirmed) order for a specific
     * product. Used to prevent duplicate order requests.
     */
    boolean existsByUser_UserIdAndProduct_ProductIdAndStatus(
            Long userId, Long productId, Order.OrderStatus status);
}
