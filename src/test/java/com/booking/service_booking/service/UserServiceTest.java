
package com.booking.service_booking.service;

import com.booking.service_booking.model.User;
import com.booking.service_booking.model.Customer;
import com.booking.service_booking.model.Role;
import com.booking.service_booking.repository.UserRepository;
import com.booking.service_booking.repository.CustomerRepository;
import com.booking.service_booking.dto.RegisterRequest;
import com.booking.service_booking.dto.LoginRequest;
import com.booking.service_booking.dto.LoginResponse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    // 1. Successful registration
    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Rahul");
        request.setEmail("rahul@example.com");
        request.setPassword("Pass@123");
        request.setPhone("9876543210");

        when(userRepository.existsByEmail("rahul@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Pass@123"))
                .thenReturn("hashed-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.registerUser(request);

        assertNotNull(result);
        assertEquals("Rahul", result.getName());
        assertEquals("rahul@example.com", result.getEmail());
        assertEquals("hashed-password", result.getPassword());

        verify(userRepository).save(any(User.class));
        verify(customerRepository).save(any(Customer.class));
    }

    // 2. Verify customer role is assigned
    @Test
    void shouldAssignCustomerRoleDuringRegistration() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Arjun");
        request.setEmail("arjun@example.com");
        request.setPassword("Pass@123");
        request.setPhone("9876543211");

        when(userRepository.existsByEmail("arjun@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode(anyString()))
                .thenReturn("hashed-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.registerUser(request);

        assertEquals(Role.CUSTOMER, result.getRole());
    }

    // 3. Reject duplicate email
    @Test
    void shouldThrowExceptionForDuplicateEmail() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Rahul");
        request.setEmail("rahul@example.com");
        request.setPassword("Pass@123");
        request.setPhone("9876543210");

        when(userRepository.existsByEmail("rahul@example.com"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.registerUser(request));

        verify(userRepository, never()).save(any(User.class));
        verify(customerRepository, never()).save(any(Customer.class));
    }

    // 4. Successful login
    @Test
    void shouldLoginUserSuccessfully() {

        LoginRequest request = new LoginRequest();
        request.setEmail("rahul@example.com");
        request.setPassword("Pass@123");

        User user = new User();
        user.setName("Rahul");
        user.setEmail("rahul@example.com");
        user.setPassword("hashed-password");
        user.setRole(Role.CUSTOMER);

        when(userRepository.findByEmail("rahul@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("Pass@123", "hashed-password"))
                .thenReturn(true);

        when(jwtService.generateToken("rahul@example.com"))
                .thenReturn("test-jwt-token");

        LoginResponse result = userService.loginUser(request);

        assertNotNull(result);
        assertEquals("rahul@example.com", result.getEmail());
        assertEquals("test-jwt-token", result.getToken());

        verify(jwtService).generateToken("rahul@example.com");
    }

    // 5. Reject incorrect password
    @Test
    void shouldThrowExceptionForIncorrectPassword() {

        LoginRequest request = new LoginRequest();
        request.setEmail("rahul@example.com");
        request.setPassword("WrongPassword");

        User user = new User();
        user.setEmail("rahul@example.com");
        user.setPassword("hashed-password");

        when(userRepository.findByEmail("rahul@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("WrongPassword", "hashed-password"))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.loginUser(request));

        verify(jwtService, never()).generateToken(anyString());
    }

    // 6. Reject unknown email
    @Test
    void shouldThrowExceptionWhenEmailDoesNotExist() {

        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@example.com");
        request.setPassword("Pass@123");

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.loginUser(request));

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtService, never()).generateToken(anyString());
    }
}
