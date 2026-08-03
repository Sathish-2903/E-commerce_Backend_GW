package com.glenwood.ecommerce.repository;

import com.glenwood.ecommerce.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for Product entity.
 * Provides CRUD operations and lookup by category for browsing.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Retrieves all products belonging to a specific category.
     * Used for category-wise product browsing.
     */
    List<Product> findByCategory_CategoryId(Long categoryId);
}
