package com.glenwood.ecommerce.exception;

/**
 * Thrown when an order is placed with zero or no items (empty cart checkout).
 */
public class EmptyCartException extends RuntimeException {

    public EmptyCartException(String message) {
        super(message);
    }
}
