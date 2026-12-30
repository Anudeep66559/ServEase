package com.booking.service_booking.dto;

public class ServiceResponse {

    private Integer id;
    private String name;
    private Double price;
    private Integer providerId;
    private String providerName;
    private boolean active;

    public ServiceResponse() {
    }

    public ServiceResponse(
            Integer id,
            String name,
            Double price,
            Integer providerId,
            String providerName) {

        this.id = id;
        this.name = name;
        this.price = price;
        this.providerId = providerId;
        this.providerName = providerName;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getProviderId() {
        return providerId;
    }

    public void setProviderId(Integer providerId) {
        this.providerId = providerId;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}