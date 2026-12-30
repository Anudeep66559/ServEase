
package com.booking.service_booking.controller;

import com.booking.service_booking.model.Customer;
import com.booking.service_booking.model.User;
import com.booking.service_booking.model.Role;
import com.booking.service_booking.repository.CustomerRepository;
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
class CustomerControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    private String token;

    @BeforeEach
    void setUp() {

        String email = "integration-user@example.com";

        if (!userRepository.existsByEmail(email)) {

            User user = new User();
            user.setName("Integration User");
            user.setEmail(email);
            user.setPassword("test-password");
            user.setRole(Role.CUSTOMER);

            userRepository.save(user);
        }

        token = jwtService.generateToken(email);
    }

    // 1. Register customer successfully
    @Test
    void shouldRegisterCustomerSuccessfully() throws Exception {

        String email = "customer-" + UUID.randomUUID() + "@example.com";

        String requestBody = """
                {
                    "name": "Integration Customer",
                    "email": "%s",
                    "phone": "9876543210"
                }
                """.formatted(email);

        mockMvc.perform(post("/customers")
                .header("Authorization", "Bearer " + token)
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Integration Customer"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.phone").value("9876543210"));
    }

    // 2. Reject invalid email
    @Test
    void shouldRejectCustomerWithInvalidEmail() throws Exception {

        String requestBody = """
                {
                    "name": "Invalid Customer",
                    "email": "invalid-email",
                    "phone": "9876543210"
                }
                """;

        mockMvc.perform(post("/customers")
                .header("Authorization", "Bearer " + token)
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    // 3. Reject invalid phone number
    @Test
    void shouldRejectCustomerWithInvalidPhone() throws Exception {

        String requestBody = """
                {
                    "name": "Invalid Customer",
                    "email": "invalidphone@example.com",
                    "phone": "12345"
                }
                """;

        mockMvc.perform(post("/customers")
                .header("Authorization", "Bearer " + token)
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    // 4. Get customer by ID
    @Test
    void shouldGetCustomerByIdSuccessfully() throws Exception {

        Customer customer = new Customer(
                "Get Test Customer",
                "gettest@example.com",
                "9876543210");

        Customer savedCustomer = customerRepository.save(customer);

        mockMvc.perform(get("/customers/" + savedCustomer.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Get Test Customer"))
                .andExpect(jsonPath("$.email").value("gettest@example.com"));
    }

    // 5. Get all customers
    @Test
    void shouldGetAllCustomersSuccessfully() throws Exception {

        String email = "list-" + UUID.randomUUID() + "@example.com";

        Customer customer = new Customer(
                "List Test Customer",
                email,
                "9876543210");

        customerRepository.save(customer);

        mockMvc.perform(get("/customers")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.email == '" + email + "')]").exists());
    }

    // 6. Customer not found
    @Test
    void shouldReturn404WhenCustomerDoesNotExist() throws Exception {

        mockMvc.perform(get("/customers/999999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    // 7. Reject unauthenticated request
    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {

        mockMvc.perform(get("/customers"))
                .andExpect(status().isUnauthorized());
    }
}
