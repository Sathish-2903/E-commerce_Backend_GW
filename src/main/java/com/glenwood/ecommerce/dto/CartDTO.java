package com.glenwood.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO used for Cart operations.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartDTO {

    private Long cartId;

    private Long userId;

    private Long productId;

    private String productName;

    private Integer quantity;

    private Integer stock;

    private Double price;
}