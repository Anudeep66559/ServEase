
package com.booking.service_booking.controller;

import com.booking.service_booking.model.Provider;
import com.booking.service_booking.model.User;
import com.booking.service_booking.model.Role;
import com.booking.service_booking.repository.ProviderRepository;
import com.booking.service_booking.repository.ServiceRepository;
import com.booking.service_booking.repository.UserRepository;
import com.booking.service_booking.service.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ServiceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private ProviderRepository providerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    private String providerToken;
    private String customerToken;
    private Integer providerId;

    @BeforeEach
    void setUp() {

        String providerEmail = "service-provider@example.com";
        String customerEmail = "service-customer@example.com";

        createUserIfAbsent(providerEmail, Role.PROVIDER);
        createUserIfAbsent(customerEmail, Role.CUSTOMER);

        providerToken = jwtService.generateToken(providerEmail);
        customerToken = jwtService.generateToken(customerEmail);

        Provider provider = providerRepository.findByEmail(providerEmail)
                .orElseGet(() -> providerRepository.save(
                        new Provider(
                                "Service Test Provider",
                                providerEmail,
                                "9876543210",
                                5)));

        providerId = provider.getId();
    }

    private void createUserIfAbsent(String email, Role role) {

        if (!userRepository.existsByEmail(email)) {

            User user = new User();
            user.setName("Integration Test User");
            user.setEmail(email);
            user.setPassword("test-password");
            user.setRole(role);

            userRepository.save(user);
        }
    }

    // 1. Provider creates service
    @Test
    void shouldCreateServiceSuccessfully() throws Exception {

        String requestBody = """
                {
                    "name": "Integration Plumbing",
                    "price": 500,
                    "providerId": %d
                }
                """.formatted(providerId);

        mockMvc.perform(post("/services")
                .header("Authorization", "Bearer " + providerToken)
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Integration Plumbing"))
                .andExpect(jsonPath("$.price").value(500));
    }

    // 2. Customer cannot create service
    @Test
    void shouldRejectCustomerCreatingService() throws Exception {

        String requestBody = """
                {
                    "name": "Customer Service",
                    "price": 500,
                    "providerId": %d
                }
                """.formatted(providerId);

        mockMvc.perform(post("/services")
                .header("Authorization", "Bearer " + customerToken)
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isForbidden());
    }

    // 3. Reject invalid price
    @Test
    void shouldRejectServiceWithInvalidPrice() throws Exception {

        String requestBody = """
                {
                    "name": "Invalid Service",
                    "price": -100,
                    "providerId": %d
                }
                """.formatted(providerId);

        mockMvc.perform(post("/services")
                .header("Authorization", "Bearer " + providerToken)
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    // 4. Get service by ID
    @Test
    void shouldGetServiceByIdSuccessfully() throws Exception {

        com.booking.service_booking.model.Service service = new com.booking.service_booking.model.Service(
                "Get Test Service",
                600.0);

        service.setProvider(providerRepository.findById(providerId).orElseThrow());

        com.booking.service_booking.model.Service saved = serviceRepository.save(service);

        mockMvc.perform(get("/services/" + saved.getId())
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Get Test Service"));
    }

    // 5. Get all services
    @Test
    void shouldGetAllServicesSuccessfully() throws Exception {

        String name = "List Service " + UUID.randomUUID();

        com.booking.service_booking.model.Service service = new com.booking.service_booking.model.Service(
                name,
                700.0);

        service.setProvider(providerRepository.findById(providerId).orElseThrow());
        serviceRepository.save(service);

        mockMvc.perform(get("/services")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // 6. Update service
    @Test
    void shouldUpdateServiceSuccessfully() throws Exception {

        com.booking.service_booking.model.Service service = new com.booking.service_booking.model.Service(
                "Old Service",
                400.0);

        service.setProvider(providerRepository.findById(providerId).orElseThrow());

        com.booking.service_booking.model.Service saved = serviceRepository.save(service);

        String requestBody = """
                {
                    "name": "Updated Service",
                    "price": 900,
                    "providerId": %d
                }
                """.formatted(providerId);

        mockMvc.perform(put("/services/" + saved.getId())
                .header("Authorization", "Bearer " + providerToken)
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Service"))
                .andExpect(jsonPath("$.price").value(900));
    }

    // 7. Delete service
    @Test
    void shouldDeleteServiceSuccessfully() throws Exception {

        com.booking.service_booking.model.Service service = new com.booking.service_booking.model.Service(
                "Delete Test Service",
                300.0);

        service.setProvider(providerRepository.findById(providerId).orElseThrow());

        com.booking.service_booking.model.Service saved = serviceRepository.save(service);

        mockMvc.perform(delete("/services/" + saved.getId())
                .header("Authorization", "Bearer " + providerToken))
                .andExpect(status().isOk())
                .andExpect(content().string("Service deleted successfully"));

        org.junit.jupiter.api.Assertions.assertFalse(
                serviceRepository.existsById(saved.getId()));
    }

    // 8. Service not found
    @Test
    void shouldReturn404WhenServiceDoesNotExist() throws Exception {

        mockMvc.perform(get("/services/999999")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isNotFound());
    }

    // 9. Reject unauthenticated request
    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {

        mockMvc.perform(get("/services"))
                .andExpect(status().isUnauthorized());
    }

    // 10. Admin can create service
    @Test
    void shouldAllowAdminToCreateService() throws Exception {

        String adminEmail = "service-admin@example.com";

        createUserIfAbsent(adminEmail, Role.ADMIN);

        String adminToken = jwtService.generateToken(adminEmail);

        String requestBody = """
                {
                    "name": "Admin Created Service",
                    "price": 1000,
                    "providerId": %d
                }
                """.formatted(providerId);

        mockMvc.perform(post("/services")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Admin Created Service"));
    }
}
