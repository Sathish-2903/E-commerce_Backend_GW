package com.glenwood.ecommerce.service;

import com.glenwood.ecommerce.dto.CartDTO;
import com.glenwood.ecommerce.entity.Cart;
import com.glenwood.ecommerce.entity.Product;
import com.glenwood.ecommerce.entity.User;
import com.glenwood.ecommerce.exception.ProductNotFoundException;
import com.glenwood.ecommerce.exception.UserNotFoundException;
import com.glenwood.ecommerce.repository.CartRepository;
import com.glenwood.ecommerce.repository.ProductRepository;
import com.glenwood.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository,
                       UserRepository userRepository,
                       ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    /**
     * Add product to cart
     */
    public CartDTO addToCart(CartDTO cartDTO) {

        User user = userRepository.findById(cartDTO.getUserId())
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        Product product = productRepository.findById(cartDTO.getProductId())
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        Optional<Cart> existingCart = cartRepository
                .findByUser_UserIdAndProduct_ProductId(
                        cartDTO.getUserId(),
                        cartDTO.getProductId());

        Cart cart;

        if (existingCart.isPresent()) {

            cart = existingCart.get();

            cart.setQuantity(
                    cart.getQuantity() + cartDTO.getQuantity());

        } else {

            cart = Cart.builder()
                    .user(user)
                    .product(product)
                    .quantity(cartDTO.getQuantity())
                    .build();
        }

        Cart savedCart = cartRepository.save(cart);

        return mapToDTO(savedCart);
    }

    /**
     * View cart by user
     */
    public List<CartDTO> viewCart(Long userId) {

        return cartRepository.findByUser_UserId(userId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Remove one cart item
     */
    public void removeCartItem(Long cartId) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() ->
                        new RuntimeException("Cart Item Not Found"));

        cartRepository.delete(cart);
    }

    /**
     * Clear cart after checkout
     */
    public void clearCart(Long userId) {

        cartRepository.deleteByUser_UserId(userId);
    }

    /**
     * Entity -> DTO
     */
    private CartDTO mapToDTO(Cart cart) {

        return CartDTO.builder()
                .cartId(cart.getCartId())
                .userId(cart.getUser().getUserId())
                .productId(cart.getProduct().getProductId())
                .productName(cart.getProduct().getProductName())
                .quantity(cart.getQuantity())
                .price(cart.getProduct().getPrice().doubleValue())
                .stock(cart.getProduct().getStock())
                .build();
    }

}