package com.glenwood.ecommerce.repository;

import com.glenwood.ecommerce.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    // View all cart items of a user
    List<Cart> findByUser_UserId(Long userId);

    // Check if the same product already exists in the user's cart
    Optional<Cart> findByUser_UserIdAndProduct_ProductId(Long userId, Long productId);

    // Delete all items after successful checkout
    void deleteByUser_UserId(Long userId);
}