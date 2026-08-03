package com.glenwood.ecommerce.exception;

/**
 * Thrown when a product does not have sufficient stock to fulfill an order.
 */
public class ProductUnavailableException extends RuntimeException {

    public ProductUnavailableException(String message) {
        super(message);
    }
}
