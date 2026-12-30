
package com.booking.service_booking.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;

import com.booking.service_booking.repository.ServiceRepository;
import com.booking.service_booking.repository.ProviderRepository;
import com.booking.service_booking.repository.BookingRepository;
import com.booking.service_booking.exception.ResourceNotFoundException;
import com.booking.service_booking.model.Provider;
import com.booking.service_booking.dto.ServiceRequest;
import com.booking.service_booking.dto.ServiceResponse;

@Service
public class ServiceService {

    private final ServiceRepository serviceRepository;
    private final ProviderRepository providerRepository;
    private final BookingRepository bookingRepository;

    public ServiceService(
            ServiceRepository serviceRepository,
            ProviderRepository providerRepository,
            BookingRepository bookingRepository) {

        this.serviceRepository = serviceRepository;
        this.providerRepository = providerRepository;
        this.bookingRepository = bookingRepository;
    }

    // Check whether the logged-in user owns the service or is an admin
    private void checkServiceOwnership(
            com.booking.service_booking.model.Service service) {

        var authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return;
        }

        if (service.getProvider() == null ||
                !service.getProvider().getEmail().equals(email)) {

            throw new AccessDeniedException(
                    "You are not authorized to manage this service");
        }
    }

    // Add service
    public ServiceResponse addService(ServiceRequest request) {

        var authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        Provider provider;

        if (isAdmin) {

            provider = providerRepository.findById(request.getProviderId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Provider not found with ID: " + request.getProviderId()));

        } else {

            provider = providerRepository.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Provider profile not found"));

            if (!provider.getId().equals(request.getProviderId())) {
                throw new AccessDeniedException(
                        "Providers can only create services under their own account");
            }
        }

        com.booking.service_booking.model.Service service = new com.booking.service_booking.model.Service();

        service.setName(request.getName());
        service.setPrice(request.getPrice());
        service.setProvider(provider);

        com.booking.service_booking.model.Service savedService = serviceRepository.save(service);

        return new ServiceResponse(
                savedService.getId(),
                savedService.getName(),
                savedService.getPrice(),
                provider.getId(),
                provider.getName());
    }

    // Get service by ID
    public ServiceResponse getServiceById(int id) {

        com.booking.service_booking.model.Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Service not found with ID: " + id));

        Integer providerId = null;
        String providerName = null;

        if (service.getProvider() != null) {
            providerId = service.getProvider().getId();
            providerName = service.getProvider().getName();
        }

        return new ServiceResponse(
                service.getId(),
                service.getName(),
                service.getPrice(),
                providerId,
                providerName);
    }

    // Delete service
    public void deleteService(int id) {

        com.booking.service_booking.model.Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Service not found with ID: " + id));

        checkServiceOwnership(service);

        // Protect existing booking history
        if (bookingRepository.existsByService_Id(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete service because booking history exists");
        }

        serviceRepository.delete(service);
    }

    // Update service
    public ServiceResponse updateService(int id, ServiceRequest request) {

        com.booking.service_booking.model.Service existingService = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Service not found with ID: " + id));

        checkServiceOwnership(existingService);

        var authentication = SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        Provider provider;

        if (isAdmin) {

            provider = providerRepository.findById(request.getProviderId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Provider not found with ID: " + request.getProviderId()));

        } else {

            provider = existingService.getProvider();

            if (provider == null ||
                    !provider.getId().equals(request.getProviderId())) {

                throw new AccessDeniedException(
                        "Providers cannot transfer services to other providers");
            }
        }

        existingService.setName(request.getName());
        existingService.setPrice(request.getPrice());

        com.booking.service_booking.model.Service savedService = serviceRepository.save(existingService);

        return new ServiceResponse(
                savedService.getId(),
                savedService.getName(),
                savedService.getPrice(),
                provider.getId(),
                provider.getName());
    }

    // Customers see only active services
    public List<ServiceResponse> getAllServices() {

        return serviceRepository.findByActiveTrue()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Providers and admins can see active and inactive services
    public List<ServiceResponse> getAllServicesForManagement() {

        return serviceRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Convert Service entity into ServiceResponse
    private ServiceResponse convertToResponse(
            com.booking.service_booking.model.Service service) {

        ServiceResponse response = new ServiceResponse(
                service.getId(),
                service.getName(),
                service.getPrice(),
                service.getProvider() != null
                        ? service.getProvider().getId()
                        : null,
                service.getProvider() != null
                        ? service.getProvider().getName()
                        : null);

        response.setActive(service.isActive());

        return response;
    }

    public ServiceResponse updateServiceAvailability(int id, boolean active) {

        com.booking.service_booking.model.Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Service not found with ID: " + id));

        // Verify provider ownership or admin access
        checkServiceOwnership(service);

        service.setActive(active);

        com.booking.service_booking.model.Service savedService = serviceRepository.save(service);

        return convertToResponse(savedService);
    }
}
