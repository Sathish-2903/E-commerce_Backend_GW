package com.glenwood.ecommerce.service;

import com.glenwood.ecommerce.dto.OrderDTO;
import com.glenwood.ecommerce.entity.Order;
import com.glenwood.ecommerce.entity.Product;
import com.glenwood.ecommerce.entity.User;
import com.glenwood.ecommerce.exception.DuplicateOrderException;
import com.glenwood.ecommerce.exception.EmptyCartException;
import com.glenwood.ecommerce.exception.OrderNotFoundException;
import com.glenwood.ecommerce.exception.ProductNotFoundException;
import com.glenwood.ecommerce.exception.ProductUnavailableException;
import com.glenwood.ecommerce.exception.UserNotFoundException;
import com.glenwood.ecommerce.repository.OrderRepository;
import com.glenwood.ecommerce.repository.ProductRepository;
import com.glenwood.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles order placement, cancellation, confirmation, and order history retrieval.
 * Stock adjustments are performed within transactional boundaries, and the
 * Product entity's @Version field guards against lost updates under
 * concurrent order placement (optimistic locking).
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                         UserRepository userRepository,
                         ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    /**
     * Places a new order for a user.
     * Validates stock availability, prevents empty-cart checkout,
     * prevents duplicate pending orders, and reduces stock on success.
     * Order is created with status PENDING and only moves to CONFIRMED
     * after successful payment (see PaymentService).
     */
    @Transactional
    public OrderDTO placeOrder(OrderDTO orderDTO) {
        if (orderDTO.getQuantity() == null || orderDTO.getQuantity() <= 0) {
            throw new EmptyCartException("Cannot place an order with zero or no items");
        }

        User user = userRepository.findById(orderDTO.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + orderDTO.getUserId()));

        Product product = productRepository.findById(orderDTO.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + orderDTO.getProductId()));

        boolean duplicatePending = orderRepository.existsByUser_UserIdAndProduct_ProductIdAndStatus(
                user.getUserId(), product.getProductId(), Order.OrderStatus.PENDING);
        if (duplicatePending) {
            throw new DuplicateOrderException(
                    "A pending order already exists for this product. Please complete or cancel it first.");
        }

        if (product.getStock() < orderDTO.getQuantity()) {
            throw new ProductUnavailableException(
                    "Insufficient stock for product: " + product.getProductName());
        }

        // Reduce stock - protected by @Version for concurrent order safety
        product.setStock(product.getStock() - orderDTO.getQuantity());
        productRepository.save(product);

        BigDecimal totalAmount = product.getPrice().multiply(BigDecimal.valueOf(orderDTO.getQuantity()));

        Order order = Order.builder()
                .orderDate(LocalDateTime.now())
                .totalAmount(totalAmount)
                .status(Order.OrderStatus.PENDING)
                .quantity(orderDTO.getQuantity())
                .user(user)
                .product(product)
                .build();

        Order savedOrder = orderRepository.save(order);
        return mapToDTO(savedOrder);
    }

    /**
     * Cancels an existing order and restores the reserved stock.
     */
    @Transactional
    public OrderDTO cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));

        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new DuplicateOrderException("Order with id " + orderId + " is already cancelled");
        }

        Product product = order.getProduct();
        product.setStock(product.getStock() + order.getQuantity());
        productRepository.save(product);

        order.setStatus(Order.OrderStatus.CANCELLED);
        Order updatedOrder = orderRepository.save(order);
        return mapToDTO(updatedOrder);
    }

    /**
     * Confirms an order after successful payment.
     * Invoked internally by PaymentService.
     */
    @Transactional
    public OrderDTO confirmOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));

        order.setStatus(Order.OrderStatus.CONFIRMED);
        Order updatedOrder = orderRepository.save(order);
        return mapToDTO(updatedOrder);
    }

    /**
     * Retrieves the complete order history for a user, most recent first.
     */
    public List<OrderDTO> getOrderHistory(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        return orderRepository.findByUser_UserIdOrderByOrderDateDesc(userId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a single order by ID.
     */
    public OrderDTO getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        return mapToDTO(order);
    }

    private OrderDTO mapToDTO(Order order) {
        return OrderDTO.builder()
                .orderId(order.getOrderId())
                .orderDate(order.getOrderDate())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .quantity(order.getQuantity())
                .userId(order.getUser().getUserId())
                .userName(order.getUser().getName())
                .productId(order.getProduct().getProductId())
                .productName(order.getProduct().getProductName())
                .build();
    }
}
