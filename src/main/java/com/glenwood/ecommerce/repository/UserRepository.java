package com.glenwood.ecommerce.repository;

import com.glenwood.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository for User entity.
 * Provides CRUD operations and custom lookup by email.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by their email address.
     * Used during registration (uniqueness check) and login.
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks whether a user already exists with the given email.
     * Used to enforce unique email registration.
     */
    boolean existsByEmail(String email);
}
