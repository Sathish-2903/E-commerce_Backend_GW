package com.glenwood.ecommerce.exception;

/**
 * Thrown when a requested user cannot be found by ID or email.
 */
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String message) {
        super(message);
    }
}
