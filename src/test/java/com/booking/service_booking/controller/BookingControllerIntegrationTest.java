
package com.booking.service_booking.controller;

import com.booking.service_booking.model.*;
import com.booking.service_booking.repository.*;
import com.booking.service_booking.service.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProviderRepository providerRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private JwtService jwtService;

    private String customerToken;
    private String secondCustomerToken;
    private String providerToken;
    private String adminToken;

    private Integer providerId;
    private Integer serviceId;

    private LocalDate bookingDate;
    private LocalTime bookingTime;

    private final String customerEmail = "booking-customer@example.com";
    private final String secondCustomerEmail = "booking-customer2@example.com";
    private final String providerEmail = "booking-provider@example.com";
    private final String adminEmail = "booking-admin@example.com";

    @BeforeEach
    void setUp() throws Exception {

        createUserIfAbsent(customerEmail, Role.CUSTOMER);
        createUserIfAbsent(secondCustomerEmail, Role.CUSTOMER);
        createUserIfAbsent(providerEmail, Role.PROVIDER);
        createUserIfAbsent(adminEmail, Role.ADMIN);

        createCustomerIfAbsent(
                customerEmail, "Booking Customer", "9876543210");

        createCustomerIfAbsent(
                secondCustomerEmail, "Second Customer", "9876543211");

        Provider provider = providerRepository.findByEmail(providerEmail)
                .orElseGet(() -> providerRepository.save(
                        new Provider(
                                "Booking Provider",
                                providerEmail,
                                "9876543212",
                                5)));

        providerId = provider.getId();

        customerToken = jwtService.generateToken(customerEmail);
        secondCustomerToken = jwtService.generateToken(secondCustomerEmail);
        providerToken = jwtService.generateToken(providerEmail);
        adminToken = jwtService.generateToken(adminEmail);

        String serviceName = "Booking Service " + UUID.randomUUID();

        com.booking.service_booking.model.Service service = new com.booking.service_booking.model.Service(
                serviceName,
                500.0);

        service.setProvider(provider);

        serviceId = serviceRepository.save(service).getId();

        bookingDate = LocalDate.now().plusDays(10);
        bookingTime = LocalTime.of(11, 30);
    }

    private void createUserIfAbsent(String email, Role role) {

        if (!userRepository.existsByEmail(email)) {

            User user = new User();
            user.setName("Booking Test User");
            user.setEmail(email);
            user.setPassword("test-password");
            user.setRole(role);

            userRepository.save(user);
        }
    }

    private void createCustomerIfAbsent(
            String email, String name, String phone) {

        if (customerRepository.findByEmail(email).isEmpty()) {

            customerRepository.save(
                    new Customer(name, email, phone));
        }
    }

    private String bookingRequestBody(Integer serviceId) {

        return """
                {
                    "serviceId": %d,
                    "bookingDate": "%s",
                    "bookingTime": "%s"
                }
                """.formatted(serviceId, bookingDate, bookingTime);
    }

    // Helper method to create a booking and extract its ID
    private int createBooking(String token) throws Exception {

        String response = mockMvc.perform(post("/bookings")
                .header("Authorization", "Bearer " + token)
                .contentType(APPLICATION_JSON)
                .content(bookingRequestBody(serviceId)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String bookingId = response.replaceAll(
                "(?s).*\"bookingId\"\\s*:\\s*(\\d+).*",
                "$1");

        return Integer.parseInt(bookingId);
    }

    // 1. Customer creates booking successfully
    @Test
    void shouldCreateBookingSuccessfully() throws Exception {

        mockMvc.perform(post("/bookings")
                .header("Authorization", "Bearer " + customerToken)
                .contentType(APPLICATION_JSON)
                .content(bookingRequestBody(serviceId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Booking Customer"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.price").value(500.0));
    }

    // 2. Provider cannot create booking
    @Test
    void shouldRejectProviderCreatingBooking() throws Exception {

        mockMvc.perform(post("/bookings")
                .header("Authorization", "Bearer " + providerToken)
                .contentType(APPLICATION_JSON)
                .content(bookingRequestBody(serviceId)))
                .andExpect(status().isForbidden());
    }

    // 3. Reject nonexistent service
    @Test
    void shouldReturn404ForNonexistentService() throws Exception {

        mockMvc.perform(post("/bookings")
                .header("Authorization", "Bearer " + customerToken)
                .contentType(APPLICATION_JSON)
                .content(bookingRequestBody(999999)))
                .andExpect(status().isNotFound());
    }

    // 4. Reject duplicate booking slot
    @Test
    void shouldRejectDuplicateBooking() throws Exception {

        createBooking(customerToken);

        mockMvc.perform(post("/bookings")
                .header("Authorization", "Bearer " + secondCustomerToken)
                .contentType(APPLICATION_JSON)
                .content(bookingRequestBody(serviceId)))
                .andExpect(status().isConflict());
    }

    // 5. Customer views their bookings
    @Test
    void shouldGetMyBookingsSuccessfully() throws Exception {

        createBooking(customerToken);

        mockMvc.perform(get("/bookings/my-bookings")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].customerName").value("Booking Customer"));
    }

    // 6. Provider views their bookings
    @Test
    void shouldGetProviderBookingsSuccessfully() throws Exception {

        createBooking(customerToken);

        mockMvc.perform(get("/bookings/provider")
                .header("Authorization", "Bearer " + providerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].serviceName").exists());
    }

    // 7. Customer cancels pending booking
    @Test
    void shouldCancelPendingBookingSuccessfully() throws Exception {

        int bookingId = createBooking(customerToken);

        mockMvc.perform(put("/bookings/" + bookingId + "/cancel")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    // 8. Another customer cannot cancel booking
    @Test
    void shouldRejectCancellationByAnotherCustomer() throws Exception {

        int bookingId = createBooking(customerToken);

        mockMvc.perform(put("/bookings/" + bookingId + "/cancel")
                .header("Authorization", "Bearer " + secondCustomerToken))
                .andExpect(status().isForbidden());
    }

    // 9. Provider accepts pending booking
    @Test
    void shouldAcceptPendingBookingSuccessfully() throws Exception {

        int bookingId = createBooking(customerToken);

        mockMvc.perform(put("/bookings/" + bookingId + "/status")
                .header("Authorization", "Bearer " + providerToken)
                .param("status", "ACCEPTED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
    }

    // 10. Reject completing pending booking
    @Test
    void shouldRejectCompletingPendingBooking() throws Exception {

        int bookingId = createBooking(customerToken);

        mockMvc.perform(put("/bookings/" + bookingId + "/status")
                .header("Authorization", "Bearer " + providerToken)
                .param("status", "COMPLETED"))
                .andExpect(status().isConflict());
    }

    // 11. Admin views all bookings
    @Test
    void shouldAllowAdminToGetAllBookings() throws Exception {

        createBooking(customerToken);

        mockMvc.perform(get("/bookings")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // 12. Unauthenticated user cannot access bookings
    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {

        mockMvc.perform(get("/bookings/my-bookings"))
                .andExpect(status().isUnauthorized());
    }

    // 13. Customer cannot access provider bookings
    @Test
    void shouldRejectCustomerAccessingProviderBookings() throws Exception {

        mockMvc.perform(get("/bookings/provider")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
    }

    // 14. Provider cannot access customer bookings
    @Test
    void shouldRejectProviderAccessingCustomerBookings() throws Exception {

        mockMvc.perform(get("/bookings/my-bookings")
                .header("Authorization", "Bearer " + providerToken))
                .andExpect(status().isForbidden());
    }
}
