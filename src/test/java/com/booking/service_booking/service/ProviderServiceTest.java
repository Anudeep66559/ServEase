
package com.booking.service_booking.service;

import com.booking.service_booking.model.Provider;
import com.booking.service_booking.repository.ProviderRepository;
import com.booking.service_booking.exception.ResourceNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProviderServiceTest {

    @Mock
    private ProviderRepository providerRepository;

    @InjectMocks
    private ProviderService providerService;

    // 1. Register provider
    @Test
    void shouldRegisterProviderSuccessfully() {

        Provider provider = new Provider(
                "Ravi Kumar",
                "ravi@example.com",
                "9876543210",
                5);

        when(providerRepository.save(provider)).thenReturn(provider);

        Provider result = providerService.registerProvider(provider);

        assertNotNull(result);
        assertEquals("Ravi Kumar", result.getName());
        assertEquals("ravi@example.com", result.getEmail());
        assertEquals("9876543210", result.getPhone());
        assertEquals(5, result.getExperience());

        verify(providerRepository, times(1)).save(provider);
    }

    // 2. Get provider by ID
    @Test
    void shouldGetProviderByIdSuccessfully() {

        Provider provider = new Provider(
                "Ravi Kumar",
                "ravi@example.com",
                "9876543210",
                5);

        when(providerRepository.findById(1))
                .thenReturn(Optional.of(provider));

        Provider result = providerService.getProviderById(1);

        assertNotNull(result);
        assertEquals("Ravi Kumar", result.getName());

        verify(providerRepository).findById(1);
    }

    // 3. Get all providers
    @Test
    void shouldGetAllProvidersSuccessfully() {

        Provider provider1 = new Provider(
                "Ravi Kumar",
                "ravi@example.com",
                "9876543210",
                5);

        Provider provider2 = new Provider(
                "Arjun Kumar",
                "arjun@example.com",
                "9876543211",
                3);

        when(providerRepository.findAll())
                .thenReturn(List.of(provider1, provider2));

        List<Provider> result = providerService.getAllProviders();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Ravi Kumar", result.get(0).getName());
        assertEquals("Arjun Kumar", result.get(1).getName());

        verify(providerRepository).findAll();
    }

    // 4. Update provider
    @Test
    void shouldUpdateProviderSuccessfully() {

        Provider existingProvider = new Provider(
                "Ravi Kumar",
                "ravi@example.com",
                "9876543210",
                5);

        Provider updatedProvider = new Provider(
                "Ravi Updated",
                "ravi.updated@example.com",
                "9876543212",
                6);

        when(providerRepository.findById(1))
                .thenReturn(Optional.of(existingProvider));

        when(providerRepository.save(existingProvider))
                .thenReturn(existingProvider);

        Provider result = providerService.updateProvider(1, updatedProvider);

        assertEquals("Ravi Updated", result.getName());
        assertEquals("ravi.updated@example.com", result.getEmail());
        assertEquals("9876543212", result.getPhone());
        assertEquals(6, result.getExperience());

        verify(providerRepository).save(existingProvider);
    }

    // 5. Delete provider
    @Test
    void shouldDeleteProviderSuccessfully() {

        Provider provider = new Provider(
                "Ravi Kumar",
                "ravi@example.com",
                "9876543210",
                5);

        when(providerRepository.findById(1))
                .thenReturn(Optional.of(provider));

        providerService.deleteProvider(1);

        verify(providerRepository).delete(provider);
    }

    // 6. Provider not found
    @Test
    void shouldThrowExceptionWhenProviderNotFound() {

        when(providerRepository.findById(999))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> providerService.getProviderById(999));

        verify(providerRepository).findById(999);
    }
}
