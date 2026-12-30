
package com.booking.service_booking.controller;

import com.booking.service_booking.model.Provider;
import com.booking.service_booking.model.User;
import com.booking.service_booking.model.Role;
import com.booking.service_booking.repository.ProviderRepository;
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
class ProviderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProviderRepository providerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    private String token;

    @BeforeEach
    void setUp() {

        String email = "provider-test-user@example.com";

        if (!userRepository.existsByEmail(email)) {

            User user = new User();
            user.setName("Provider Test User");
            user.setEmail(email);
            user.setPassword("test-password");
            user.setRole(Role.CUSTOMER);

            userRepository.save(user);
        }

        token = jwtService.generateToken(email);
    }

    // 1. Register provider successfully
    @Test
    void shouldRegisterProviderSuccessfully() throws Exception {

        String email = "provider-" + UUID.randomUUID() + "@example.com";

        String requestBody = """
                {
                    "name": "Integration Provider",
                    "email": "%s",
                    "phone": "9876543210",
                    "experience": 5
                }
                """.formatted(email);

        mockMvc.perform(post("/providers")
                .header("Authorization", "Bearer " + token)
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Integration Provider"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.phone").value("9876543210"))
                .andExpect(jsonPath("$.experience").value(5));
    }

    // 2. Reject invalid provider email
    @Test
    void shouldRejectProviderWithInvalidEmail() throws Exception {

        String requestBody = """
                {
                    "name": "Invalid Provider",
                    "email": "wrong-email",
                    "phone": "9876543210",
                    "experience": 5
                }
                """;

        mockMvc.perform(post("/providers")
                .header("Authorization", "Bearer " + token)
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    // 3. Get provider by ID
    @Test
    void shouldGetProviderByIdSuccessfully() throws Exception {

        String email = "get-" + UUID.randomUUID() + "@example.com";

        Provider provider = new Provider(
                "Get Test Provider",
                email,
                "9876543210",
                5);

        Provider savedProvider = providerRepository.save(provider);

        mockMvc.perform(get("/providers/" + savedProvider.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Get Test Provider"))
                .andExpect(jsonPath("$.email").value(email));
    }

    // 4. Get all providers
    @Test
    void shouldGetAllProvidersSuccessfully() throws Exception {

        String email = "list-" + UUID.randomUUID() + "@example.com";

        Provider provider = new Provider(
                "List Test Provider",
                email,
                "9876543210",
                3);

        providerRepository.save(provider);

        mockMvc.perform(get("/providers")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.email == '" + email + "')]").exists());
    }

    // 5. Update provider
    @Test
    void shouldUpdateProviderSuccessfully() throws Exception {

        String email = "update-" + UUID.randomUUID() + "@example.com";

        Provider provider = new Provider(
                "Old Provider",
                email,
                "9876543210",
                2);

        Provider savedProvider = providerRepository.save(provider);

        String updatedEmail = "updated-" + UUID.randomUUID() + "@example.com";

        String requestBody = """
                {
                    "name": "Updated Provider",
                    "email": "%s",
                    "phone": "9876543212",
                    "experience": 7
                }
                """.formatted(updatedEmail);

        mockMvc.perform(put("/providers/" + savedProvider.getId())
                .header("Authorization", "Bearer " + token)
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Provider"))
                .andExpect(jsonPath("$.email").value(updatedEmail))
                .andExpect(jsonPath("$.phone").value("9876543212"))
                .andExpect(jsonPath("$.experience").value(7));
    }

    // 6. Delete provider
    @Test
    void shouldDeleteProviderSuccessfully() throws Exception {

        String email = "delete-" + UUID.randomUUID() + "@example.com";

        Provider provider = new Provider(
                "Delete Test Provider",
                email,
                "9876543210",
                4);

        Provider savedProvider = providerRepository.save(provider);

        mockMvc.perform(delete("/providers/" + savedProvider.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("Provider deleted successfully"));

        org.junit.jupiter.api.Assertions.assertFalse(
                providerRepository.existsById(savedProvider.getId()));
    }

    // 7. Provider not found
    @Test
    void shouldReturn404WhenProviderDoesNotExist() throws Exception {

        mockMvc.perform(get("/providers/999999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    // 8. Reject unauthenticated request
    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {

        mockMvc.perform(get("/providers"))
                .andExpect(status().isUnauthorized());
    }
}
