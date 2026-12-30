
package com.booking.service_booking.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.booking.service_booking.dto.ServiceRequest;
import com.booking.service_booking.dto.ServiceResponse;
import com.booking.service_booking.service.ServiceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/services")
public class ServiceController {

    private final ServiceService serviceService;

    public ServiceController(ServiceService serviceService) {
        this.serviceService = serviceService;
    }

    // Add service
    @PreAuthorize("hasAnyRole('PROVIDER', 'ADMIN')")
    @PostMapping
    public ServiceResponse addService(@Valid @RequestBody ServiceRequest request) {
        return serviceService.addService(request);
    }

    // Update service
    @PreAuthorize("hasAnyRole('PROVIDER', 'ADMIN')")
    @PutMapping("/{id}")
    public ServiceResponse updateService(
            @PathVariable int id,
            @Valid @RequestBody ServiceRequest request) {

        return serviceService.updateService(id, request);
    }

    // Get service by ID
    @PreAuthorize("hasAnyRole('CUSTOMER', 'PROVIDER', 'ADMIN')")
    @GetMapping("/{id}")
    public ServiceResponse getServiceById(@PathVariable int id) {
        return serviceService.getServiceById(id);
    }

    // Delete service
    @PreAuthorize("hasAnyRole('PROVIDER', 'ADMIN')")
    @DeleteMapping("/{id}")
    public String deleteService(@PathVariable int id) {
        serviceService.deleteService(id);
        return "Service deleted successfully";
    }

    // Customers see only active services
    @PreAuthorize("hasAnyRole('CUSTOMER', 'PROVIDER', 'ADMIN')")
    @GetMapping
    public List<ServiceResponse> getServices() {
        return serviceService.getAllServices();
    }

    // Providers and admins see all services
    @PreAuthorize("hasAnyRole('PROVIDER', 'ADMIN')")
    @GetMapping("/manage")
    public List<ServiceResponse> getServicesForManagement() {
        return serviceService.getAllServicesForManagement();
    }

    @PutMapping("/{id}/availability")
    @PreAuthorize("hasAnyRole('PROVIDER', 'ADMIN')")
    public ServiceResponse updateServiceAvailability(
            @PathVariable int id,
            @RequestParam boolean active) {

        return serviceService.updateServiceAvailability(id, active);
    }
}
