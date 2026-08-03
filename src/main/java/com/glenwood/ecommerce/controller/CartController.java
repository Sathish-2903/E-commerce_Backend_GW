package com.glenwood.ecommerce.controller;

import com.glenwood.ecommerce.dto.CartDTO;
import com.glenwood.ecommerce.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST APIs for Shopping Cart
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * Add product to cart
     * POST /api/cart
     */
    @PostMapping
    public ResponseEntity<CartDTO> addToCart(@Valid @RequestBody CartDTO cartDTO) {

        CartDTO savedCart = cartService.addToCart(cartDTO);

        return new ResponseEntity<>(savedCart, HttpStatus.CREATED);
    }

    /**
     * View cart by user
     * GET /api/cart/{userId}
     */
    @GetMapping("/{userId}")
    public ResponseEntity<List<CartDTO>> viewCart(@PathVariable Long userId) {

        return ResponseEntity.ok(cartService.viewCart(userId));
    }

    /**
     * Remove one item from cart
     * DELETE /api/cart/{cartId}
     */
    @DeleteMapping("/{cartId}")
    public ResponseEntity<String> removeCartItem(@PathVariable Long cartId) {

        cartService.removeCartItem(cartId);

        return ResponseEntity.ok("Item removed from cart successfully.");
    }

    /**
     * Clear complete cart
     * DELETE /api/cart/user/{userId}
     */
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<String> clearCart(@PathVariable Long userId) {

        cartService.clearCart(userId);

        return ResponseEntity.ok("Cart cleared successfully.");
    }

}