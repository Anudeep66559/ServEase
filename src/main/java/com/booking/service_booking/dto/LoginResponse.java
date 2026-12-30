package com.booking.service_booking.dto;

import com.booking.service_booking.model.Role;

public class LoginResponse {

    private Integer id;
    private String name;
    private String email;
    private Role role;
    private String token;

    public LoginResponse(Integer id, String name, String email,
            Role role, String token) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.token = token;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public String getToken() {
        return token;
    }
}