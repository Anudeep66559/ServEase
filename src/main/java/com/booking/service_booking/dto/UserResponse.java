package com.booking.service_booking.dto;

import com.booking.service_booking.model.Role;

public class UserResponse {

    private Integer id;
    private String name;
    private String email;
    private Role role;

    public UserResponse(Integer id, String name, String email, Role role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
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
}