package com.glenwood.ecommerce.exception;

/**
 * Thrown when a payment attempt is invalid, e.g., amount mismatch,
 * payment on a cancelled order, or a duplicate payment on an already-paid order.
 */
public class InvalidPaymentException extends RuntimeException {

    public InvalidPaymentException(String message) {
        super(message);
    }
}
