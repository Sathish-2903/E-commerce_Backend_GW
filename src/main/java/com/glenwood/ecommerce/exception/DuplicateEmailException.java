package com.glenwood.ecommerce.exception;

/**
 * Thrown during registration when the provided email is already in use.
 * Added to enforce the "unique email registration" business rule, which
 * is distinct from an invalid login attempt.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String message) {
        super(message);
    }
}
