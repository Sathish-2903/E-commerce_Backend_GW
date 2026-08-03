package com.glenwood.ecommerce.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Order.
 * userId and productId are required inputs when placing an order;
 * the remaining fields are populated in responses.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {

    private Long orderId;

    private LocalDateTime orderDate;

    private BigDecimal totalAmount;

    private String status;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be at least 1")
    private Integer quantity;

    @NotNull(message = "User ID is required")
    private Long userId;

    // Populated only in responses
    private String userName;

    @NotNull(message = "Product ID is required")
    private Long productId;

    // Populated only in responses
    private String productName;
}
