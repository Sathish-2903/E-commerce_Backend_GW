package com.glenwood.ecommerce.exception;

/**
 * Thrown when a requested order (or its associated payment) cannot be found.
 */
public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String message) {
        super(message);
    }
}
