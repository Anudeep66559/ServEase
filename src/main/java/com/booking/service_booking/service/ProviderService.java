package com.booking.service_booking.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.booking.service_booking.model.Provider;
import com.booking.service_booking.repository.ProviderRepository;
import com.booking.service_booking.exception.ResourceNotFoundException;

@Service
public class ProviderService {

    private final ProviderRepository providerRepository;

    public ProviderService(ProviderRepository providerRepository) {
        this.providerRepository = providerRepository;
    }

    // Register a provider
    public Provider registerProvider(Provider provider) {
        return providerRepository.save(provider);
    }

    // Get all providers
    public List<Provider> getAllProviders() {
        return providerRepository.findAll();
    }

    // Get provider by ID
    public Provider getProviderById(Integer id) {
        return providerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));
    }

    // Update provider
    public Provider updateProvider(Integer id, Provider updatedProvider) {

        Provider existingProvider = getProviderById(id);

        existingProvider.setName(updatedProvider.getName());
        existingProvider.setEmail(updatedProvider.getEmail());
        existingProvider.setPhone(updatedProvider.getPhone());
        existingProvider.setExperience(updatedProvider.getExperience());

        return providerRepository.save(existingProvider);
    }

    // Delete provider
    public void deleteProvider(Integer id) {

        Provider provider = getProviderById(id);

        providerRepository.delete(provider);
    }
}