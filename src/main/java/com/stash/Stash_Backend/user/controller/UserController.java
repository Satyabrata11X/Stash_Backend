
package com.stash.Stash_Backend.user.controller;

import com.stash.Stash_Backend.user.dto.*;
import com.stash.Stash_Backend.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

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


    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMyProfile(
            @AuthenticationPrincipal UUID userId
    ) {
        UserProfileResponse response = userService.getMyProfile(userId);

        return ResponseEntity.ok(response);
    }


    @PatchMapping("/me")
    public ResponseEntity<UserProfileResponse> updateMyProfile(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody UpdateProfileRequest request
    ) {

        UserProfileResponse response =
                userService.updateMyProfile(userId, request);

        return ResponseEntity.ok(response);
    }


    @PatchMapping("/me/password")
    public ResponseEntity<String> changePassword(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody ChangePasswordRequest request
    ) {

        userService.changePassword(userId, request);

        return ResponseEntity.ok("Password changed successfully");
    }


    @DeleteMapping("/me")
    public ResponseEntity<String> deactivateMyAccount(
            @AuthenticationPrincipal UUID userId
    ) {

        userService.deactivateMyAccount(userId);

        return ResponseEntity.ok("Account deactivated successfully");
    }




    // Admin: Get all registered users
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {

        List<AdminUserResponse> users = userService.getAllUsers();

        return ResponseEntity.ok(users);
    }



    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<AdminUserResponse> getUserById(
            @PathVariable UUID id
    ) {

        AdminUserResponse response = userService.getUserById(id);

        return ResponseEntity.ok(response);
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/activate")
    public ResponseEntity<String> activateUser(
            @PathVariable UUID id
    ) {

        userService.activateUser(id);

        return ResponseEntity.ok("User account activated successfully");
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<String> deactivateUser(
            @PathVariable UUID id
    ) {

        userService.deactivateUser(id);

        return ResponseEntity.ok("User account deactivated successfully");
    }


}
