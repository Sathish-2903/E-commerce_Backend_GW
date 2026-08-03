package com.glenwood.ecommerce.exception;

/**
 * Thrown when a duplicate order request is detected, e.g., a pending order
 * already exists for the same user and product, or an order is already cancelled.
 */
public class DuplicateOrderException extends RuntimeException {

    public DuplicateOrderException(String message) {
        super(message);
    }
}
