package com.glenwood.ecommerce.repository;

import com.glenwood.ecommerce.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for Category entity.
 * Provides standard CRUD operations for managing product categories.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
