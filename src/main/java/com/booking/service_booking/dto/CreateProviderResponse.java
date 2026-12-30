
package com.booking.service_booking.dto;

public class CreateProviderResponse {

    private Integer userId;
    private Integer providerId;
    private String name;
    private String email;
    private String phone;
    private Integer experience;
    private String role;

    public CreateProviderResponse(
            Integer userId,
            Integer providerId,
            String name,
            String email,
            String phone,
            Integer experience,
            String role) {

        this.userId = userId;
        this.providerId = providerId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.experience = experience;
        this.role = role;
    }

    public Integer getUserId() {
        return userId;
    }

    public Integer getProviderId() {
        return providerId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public Integer getExperience() {
        return experience;
    }

    public String getRole() {
        return role;
    }
}
