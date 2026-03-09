package com.cardemo.controller;

import com.cardemo.dto.PagedResponse;
import com.cardemo.dto.UserAddRequest;
import com.cardemo.dto.UserUpdateRequest;
import com.cardemo.model.UserSecurity;
import com.cardemo.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * User management controller - REST endpoints replacing CICS COUSR00C/01C/02C/03C screens.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * GET /api/users - List users with pagination.
     * Replaces COUSR00C (User List) CICS transaction.
     */
    @GetMapping
    public ResponseEntity<PagedResponse<UserSecurity>> listUsers(
            @RequestParam(required = false) String startUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(userService.listUsers(startUserId, page, size));
    }

    /**
     * GET /api/users/{userId} - Get user details.
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserSecurity> getUser(@PathVariable String userId) {
        return ResponseEntity.ok(userService.getUser(userId));
    }

    /**
     * POST /api/users - Add new user.
     * Replaces COUSR01C (User Add) CICS transaction.
     * Validates user ID, first/last name, password, user type (A/U).
     */
    @PostMapping
    public ResponseEntity<UserSecurity> addUser(@RequestBody UserAddRequest request) {
        return ResponseEntity.ok(userService.addUser(request));
    }

    /**
     * PUT /api/users/{userId} - Update user.
     * Replaces COUSR02C (User Update) CICS transaction.
     */
    @PutMapping("/{userId}")
    public ResponseEntity<UserSecurity> updateUser(
            @PathVariable String userId,
            @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(userService.updateUser(userId, request));
    }

    /**
     * DELETE /api/users/{userId} - Delete user.
     * Replaces COUSR03C (User Delete) CICS transaction.
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable String userId) {
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}
