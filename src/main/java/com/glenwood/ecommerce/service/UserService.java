package com.glenwood.ecommerce.service;

import com.glenwood.ecommerce.dto.UserDTO;
import com.glenwood.ecommerce.entity.User;
import com.glenwood.ecommerce.exception.DuplicateEmailException;
import com.glenwood.ecommerce.exception.InvalidLoginException;
import com.glenwood.ecommerce.exception.UserNotFoundException;
import com.glenwood.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;

/**
 * Handles user registration, login, and profile retrieval.
 * NOTE: For simplicity, passwords are stored in plain text here.
 * In a production system, passwords must be hashed (e.g., BCrypt)
 * before persistence - this is out of scope for the current requirements.
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Registers a new user after verifying the email is not already in use.
     */
    public UserDTO registerUser(UserDTO userDTO) {
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new DuplicateEmailException("Email already registered: " + userDTO.getEmail());
        }

        User user = User.builder()
                .name(userDTO.getName())
                .email(userDTO.getEmail())
                .password(userDTO.getPassword())
                .phone(userDTO.getPhone())
                .build();

        User savedUser = userRepository.save(user);
        return mapToDTO(savedUser);
    }

    /**
     * Validates login credentials against stored user data.
     */
    public UserDTO login(UserDTO loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new InvalidLoginException("Invalid email or password"));

        if (!user.getPassword().equals(loginRequest.getPassword())) {
            throw new InvalidLoginException("Invalid email or password");
        }

        return mapToDTO(user);
    }

    /**
     * Retrieves a user's profile by ID.
     */
    public UserDTO getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        return mapToDTO(user);
    }

    /**
     * Manually maps a User entity to UserDTO.
     * Password is intentionally excluded to avoid exposing sensitive data.
     */
    private UserDTO mapToDTO(User user) {
        return UserDTO.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .build();
    }
}
