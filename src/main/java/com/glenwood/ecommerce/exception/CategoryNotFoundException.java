package com.glenwood.ecommerce.exception;

/**
 * Thrown when a requested category cannot be found by ID,
 * e.g., when adding or updating a product with a non-existent category.
 */
public class CategoryNotFoundException extends RuntimeException {

    public CategoryNotFoundException(String message) {
        super(message);
    }
}
