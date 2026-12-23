package com.lms.user.controller;

import com.lms.user.model.UserProfile;
import com.lms.user.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Student, Instructor, and Admin profile management APIs")
public class UserProfileController {

    private final UserProfileService service;

    public UserProfileController(UserProfileService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Create a user profile")
    public ResponseEntity<UserProfile> create(@Valid @RequestBody UserProfile profile) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createProfile(profile));
    }

    @GetMapping
    @Operation(summary = "List all user profiles")
    public ResponseEntity<List<UserProfile>> getAll() {
        return ResponseEntity.ok(service.getAllProfiles());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user profile by ID")
    public ResponseEntity<UserProfile> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get user profile by email")
    public ResponseEntity<UserProfile> getByEmail(@PathVariable String email) {
        return ResponseEntity.ok(service.getByEmail(email));
    }

    @GetMapping("/role/{role}")
    @Operation(summary = "List users by role (ADMIN, INSTRUCTOR, STUDENT)")
    public ResponseEntity<List<UserProfile>> getByRole(@PathVariable String role) {
        return ResponseEntity.ok(service.getByRole(role));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user profile")
    public ResponseEntity<UserProfile> update(@PathVariable Long id, @Valid @RequestBody UserProfile profile) {
        return ResponseEntity.ok(service.updateProfile(id, profile));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user profile")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        service.deleteProfile(id);
        return ResponseEntity.ok(Map.of("message", "User profile deleted successfully"));
    }
}
