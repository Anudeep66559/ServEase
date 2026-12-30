package com.booking.service_booking.controller;

import com.booking.service_booking.dto.UpdateRoleRequest;
import com.booking.service_booking.dto.UserResponse;
import com.booking.service_booking.service.UserService;

import jakarta.validation.Valid;
import com.booking.service_booking.dto.CreateProviderRequest;
import com.booking.service_booking.dto.CreateProviderResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    // Get all users
    @GetMapping("/users")
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    // Get user by ID
    @GetMapping("/users/{id}")
    public UserResponse getUserById(@PathVariable Integer id) {
        return userService.getUserById(id);
    }

    @PutMapping("/users/{id}/role")
    public UserResponse updateUserRole(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateRoleRequest request) {

        return userService.updateUserRole(id, request.getRole());
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
    }

    @PostMapping("/providers")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateProviderResponse createProvider(
            @Valid @RequestBody CreateProviderRequest request) {

        return userService.createProvider(request);
    }

}