package com.booking.service_booking.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.booking.service_booking.model.Provider;
import com.booking.service_booking.service.ProviderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/providers")
public class ProviderController {

    private final ProviderService providerService;

    public ProviderController(ProviderService providerService) {
        this.providerService = providerService;
    }

    // Register a provider
    @PostMapping
    public Provider registerProvider(@Valid @RequestBody Provider provider) {
        return providerService.registerProvider(provider);
    }

    // Get all providers
    @GetMapping
    public List<Provider> getAllProviders() {
        return providerService.getAllProviders();
    }

    // Get provider by ID
    @GetMapping("/{id}")
    public Provider getProviderById(@PathVariable Integer id) {
        return providerService.getProviderById(id);
    }

    // Update provider
    @PutMapping("/{id}")
    public Provider updateProvider(
            @PathVariable Integer id,
            @Valid @RequestBody Provider provider) {

        return providerService.updateProvider(id, provider);
    }

    // Delete provider
    @DeleteMapping("/{id}")
    public String deleteProvider(@PathVariable Integer id) {

        providerService.deleteProvider(id);

        return "Provider deleted successfully";
    }
}