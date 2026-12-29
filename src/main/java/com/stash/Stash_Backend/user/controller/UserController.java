
package com.stash.Stash_Backend.user.controller;

import com.stash.Stash_Backend.user.dto.LoginRequest;
import com.stash.Stash_Backend.user.dto.LoginResponse;
import com.stash.Stash_Backend.user.dto.RegisterRequest;
import com.stash.Stash_Backend.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // User Registration
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        userService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("User registered successfully");
    }

    // User Login
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        LoginResponse response = userService.login(request);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/test-auth")
    public ResponseEntity<String> testAuthentication() {
        return ResponseEntity.ok("JWT authentication successful");
    }

}
