
package com.booking.service_booking.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.Optional;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import com.booking.service_booking.repository.ServiceRepository;
import com.booking.service_booking.repository.ProviderRepository;
import com.booking.service_booking.repository.BookingRepository;

import com.booking.service_booking.dto.ServiceRequest;
import com.booking.service_booking.dto.ServiceResponse;

import com.booking.service_booking.model.Provider;

import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ServiceServiceTest {

    @Mock
    private ServiceRepository serviceRepository;

    @Mock
    private ProviderRepository providerRepository;

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private ServiceService serviceService;

    @BeforeEach
    void setUp() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin@gmail.com",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // TEST 1: Successfully create a service

    @Test
    void shouldCreateServiceSuccessfully() {

        Provider provider = mock(Provider.class);

        ServiceRequest request = new ServiceRequest();
        request.setName("Plumbing");
        request.setPrice(500.0);
        request.setProviderId(2);

        when(providerRepository.findById(2))
                .thenReturn(Optional.of(provider));

        when(provider.getId()).thenReturn(2);
        when(provider.getName()).thenReturn("Ravi Kumar");

        when(serviceRepository.save(
                org.mockito.ArgumentMatchers.any(
                        com.booking.service_booking.model.Service.class)))
                .thenAnswer(invocation -> {

                    com.booking.service_booking.model.Service savedService = invocation.getArgument(0);

                    ReflectionTestUtils.setField(savedService, "id", 10);

                    return savedService;
                });

        ServiceResponse response = serviceService.addService(request);

        assertNotNull(response);
        assertEquals(10, response.getId());
        assertEquals("Plumbing", response.getName());
        assertEquals(500.0, response.getPrice());
        assertEquals(2, response.getProviderId());
        assertEquals("Ravi Kumar", response.getProviderName());
    }

    // TEST 2: Successfully retrieve service by ID

    @Test
    void shouldGetServiceByIdSuccessfully() {

        Provider provider = mock(Provider.class);

        com.booking.service_booking.model.Service service = mock(com.booking.service_booking.model.Service.class);

        when(serviceRepository.findById(10))
                .thenReturn(Optional.of(service));

        when(service.getId()).thenReturn(10);
        when(service.getName()).thenReturn("Plumbing");
        when(service.getPrice()).thenReturn(500.0);

        when(service.getProvider()).thenReturn(provider);
        when(provider.getId()).thenReturn(2);
        when(provider.getName()).thenReturn("Ravi Kumar");

        ServiceResponse response = serviceService.getServiceById(10);

        assertNotNull(response);
        assertEquals(10, response.getId());
        assertEquals("Plumbing", response.getName());
        assertEquals(500.0, response.getPrice());
        assertEquals(2, response.getProviderId());
        assertEquals("Ravi Kumar", response.getProviderName());
    }

    // TEST 3: Successfully update service

    @Test
    void shouldUpdateServiceSuccessfully() {

        com.booking.service_booking.model.Service existingService = new com.booking.service_booking.model.Service();

        Provider provider = mock(Provider.class);

        ReflectionTestUtils.setField(existingService, "id", 10);

        ServiceRequest request = new ServiceRequest();
        request.setName("Advanced Plumbing");
        request.setPrice(800.0);
        request.setProviderId(2);

        when(serviceRepository.findById(10))
                .thenReturn(Optional.of(existingService));

        when(providerRepository.findById(2))
                .thenReturn(Optional.of(provider));

        when(provider.getId()).thenReturn(2);
        when(provider.getName()).thenReturn("Ravi Kumar");

        when(serviceRepository.save(existingService))
                .thenReturn(existingService);

        ServiceResponse response = serviceService.updateService(10, request);

        assertNotNull(response);
        assertEquals(10, response.getId());
        assertEquals("Advanced Plumbing", response.getName());
        assertEquals(800.0, response.getPrice());
        assertEquals(2, response.getProviderId());
        assertEquals("Ravi Kumar", response.getProviderName());

        verify(serviceRepository).save(existingService);
    }

    // TEST 4: Successfully delete service

    @Test
    void shouldDeleteServiceSuccessfully() {

        com.booking.service_booking.model.Service service = new com.booking.service_booking.model.Service();

        ReflectionTestUtils.setField(service, "id", 10);

        when(serviceRepository.findById(10))
                .thenReturn(Optional.of(service));

        when(bookingRepository.existsByService_Id(10))
                .thenReturn(false);

        serviceService.deleteService(10);

        verify(serviceRepository).findById(10);
        verify(bookingRepository).existsByService_Id(10);
        verify(serviceRepository).delete(service);
    }

    // TEST 5: Service not found

    @Test
    void shouldThrowExceptionWhenServiceNotFound() {

        when(serviceRepository.findById(999))
                .thenReturn(Optional.empty());

        assertThrows(
                com.booking.service_booking.exception.ResourceNotFoundException.class,
                () -> serviceService.getServiceById(999));
    }
}
