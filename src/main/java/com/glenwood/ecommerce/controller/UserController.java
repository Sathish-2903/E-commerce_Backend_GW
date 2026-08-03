package com.glenwood.ecommerce.controller;

import com.glenwood.ecommerce.dto.UserDTO;
import com.glenwood.ecommerce.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Exposes REST APIs for user registration, login, and profile retrieval.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Registers a new user.
     * POST /api/users/register
     */
    @PostMapping("/register")
    public ResponseEntity<UserDTO> registerUser(@Valid @RequestBody UserDTO userDTO) {
        UserDTO registeredUser = userService.registerUser(userDTO);
        return new ResponseEntity<>(registeredUser, HttpStatus.CREATED);
    }

    /**
     * Authenticates a user using email and password.
     * POST /api/users/login
     */
//    @PostMapping("/login")
//    public ResponseEntity<UserDTO> login(@Valid @RequestBody UserDTO loginRequest) {
//        UserDTO loggedInUser = userService.login(loginRequest);
//        return ResponseEntity.ok(loggedInUser);
//    }

//    @PostMapping("/login")
//    public ResponseEntity<Map<String, Object>> login(@RequestBody UserDTO loginRequest) {
//
//        UserDTO user = userService.login(loginRequest);
//
//        Map<String, Object> response = new HashMap<>();
//        response.put("message", "Login Successful");
//        response.put("user", user);
//
//        return ResponseEntity.ok(response);
//    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@Valid @RequestBody UserDTO loginRequest) {

        userService.login(loginRequest);

        return ResponseEntity.ok("Login Successful");
    }

    /**
     * Retrieves a user's profile by ID.
     * GET /api/users/{userId}
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long userId) {
        UserDTO userDTO = userService.getUserById(userId);
        return ResponseEntity.ok(userDTO);
    }
}
