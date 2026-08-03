package com.glenwood.ecommerce.exception;

/**
 * Thrown when a requested product cannot be found by ID.
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String message) {
        super(message);
    }
}
