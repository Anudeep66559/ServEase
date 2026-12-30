package com.booking.service_booking.controller;

import com.booking.service_booking.dto.RegisterRequest;
import com.booking.service_booking.dto.UserResponse;
import com.booking.service_booking.dto.LoginRequest;
import com.booking.service_booking.dto.LoginResponse;
import com.booking.service_booking.model.User;
import com.booking.service_booking.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerUser(
            @Valid @RequestBody RegisterRequest request) {

        User savedUser = userService.registerUser(request);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole());
    }

    @PostMapping("/login")
    public LoginResponse loginUser(@RequestBody LoginRequest request) {
        return userService.loginUser(request);
    }
}