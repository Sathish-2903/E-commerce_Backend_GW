package com.glenwood.ecommerce.exception;

/**
 * Thrown when login credentials (email/password) are invalid.
 */
public class InvalidLoginException extends RuntimeException {

    public InvalidLoginException(String message) {
        super(message);
    }
}
