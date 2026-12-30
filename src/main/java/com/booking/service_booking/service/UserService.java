package com.booking.service_booking.service;

import com.booking.service_booking.model.User;
import com.booking.service_booking.repository.UserRepository;
import java.util.List;
import com.booking.service_booking.dto.UserResponse;
import com.booking.service_booking.exception.ResourceNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.booking.service_booking.dto.ChangePasswordRequest;
import org.springframework.security.core.Authentication;
import com.booking.service_booking.dto.CreateProviderRequest;
import com.booking.service_booking.dto.CreateProviderResponse;
import com.booking.service_booking.dto.LoginRequest;
import com.booking.service_booking.dto.LoginResponse;
import com.booking.service_booking.dto.RegisterRequest;
import com.booking.service_booking.model.Role;
import com.booking.service_booking.model.Customer;
import com.booking.service_booking.repository.BookingRepository;
import com.booking.service_booking.repository.CustomerRepository;
import com.booking.service_booking.repository.ProviderRepository;
import com.booking.service_booking.repository.ServiceRepository;
import com.booking.service_booking.model.Provider;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ProviderRepository providerRepository;
    private final BookingRepository bookingRepository;
    private final ServiceRepository serviceRepository;

    public UserService(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            ProviderRepository providerRepository,
            BookingRepository bookingRepository,
            ServiceRepository serviceRepository) {

        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.providerRepository = providerRepository;
        this.bookingRepository = bookingRepository;
        this.serviceRepository = serviceRepository;
    }

    @Transactional
    public User registerUser(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.CUSTOMER);

        User savedUser = userRepository.save(user);

        Customer customer = new Customer(
                request.getName(),
                request.getEmail(),
                request.getPhone());

        customerRepository.save(customer);

        return savedUser;
    }

    public LoginResponse loginUser(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail());

        return new LoginResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                token);
    }

    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole()))
                .toList();
    }

    public UserResponse getUserById(Integer id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole());
    }

    @Transactional
    public UserResponse updateUserRole(Integer id, Role newRole) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        Role currentRole = user.getRole();

        if (currentRole == newRole) {
            throw new IllegalArgumentException("User already has this role");
        }

        // CUSTOMER to PROVIDER
        if (currentRole == Role.CUSTOMER && newRole == Role.PROVIDER) {

            Customer customer = customerRepository.findByEmail(user.getEmail())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

            if (providerRepository.findByEmail(user.getEmail()).isEmpty()) {

                Provider provider = new Provider(
                        customer.getName(),
                        customer.getEmail(),
                        customer.getPhone(),
                        0);

                providerRepository.save(provider);
            }
        }

        // PROVIDER to CUSTOMER
        else if (currentRole == Role.PROVIDER && newRole == Role.CUSTOMER) {

            Provider provider = providerRepository.findByEmail(user.getEmail())
                    .orElseThrow(() -> new ResourceNotFoundException("Provider profile not found"));

            if (customerRepository.findByEmail(user.getEmail()).isEmpty()) {

                Customer customer = new Customer(
                        provider.getName(),
                        provider.getEmail(),
                        provider.getPhone());

                customerRepository.save(customer);
            }
        }

        else {
            throw new IllegalArgumentException(
                    "This role transition is not supported");
        }

        user.setRole(newRole);
        userRepository.save(user);

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole());
    }

    @Transactional
    public void deleteUser(Integer id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        String loggedInEmail = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        // Prevent admin from deleting their own account
        if (user.getEmail().equals(loggedInEmail)) {
            throw new IllegalArgumentException("You cannot delete your own account");
        }

        // Prevent deletion of admin accounts
        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admin accounts cannot be deleted");
        }

        // Delete customer account
        if (user.getRole() == Role.CUSTOMER) {

            if (bookingRepository.existsByCustomer_Email(user.getEmail())) {
                throw new IllegalArgumentException(
                        "Cannot delete customer with existing booking history");
            }

            Customer customer = customerRepository.findByEmail(user.getEmail())
                    .orElse(null);

            if (customer != null) {
                customerRepository.delete(customer);
            }
        }

        // Delete provider account
        else if (user.getRole() == Role.PROVIDER) {

            if (bookingRepository.existsByService_Provider_Email(user.getEmail())) {
                throw new IllegalArgumentException(
                        "Cannot delete provider with existing booking history");
            }

            Provider provider = providerRepository.findByEmail(user.getEmail())
                    .orElse(null);

            if (provider != null) {

                List<com.booking.service_booking.model.Service> services = serviceRepository
                        .findByProvider_Email(user.getEmail());

                serviceRepository.deleteAll(services);

                providerRepository.delete(provider);
            }
        }

        userRepository.delete(user);
    }

    @Transactional
    public CreateProviderResponse createProvider(CreateProviderRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        if (providerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Provider profile already exists");
        }

        User user = new User(
                request.getName(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                Role.PROVIDER);

        User savedUser = userRepository.save(user);

        Provider provider = new Provider(
                request.getName(),
                request.getEmail(),
                request.getPhone(),
                request.getExperience());

        Provider savedProvider = providerRepository.save(provider);

        return new CreateProviderResponse(
                savedUser.getId(),
                savedProvider.getId(),
                savedProvider.getName(),
                savedProvider.getEmail(),
                savedProvider.getPhone(),
                savedProvider.getExperience(),
                savedUser.getRole().name());
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException("Current password is incorrect");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException(
                    "New password and confirm password do not match");
        }

        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "New password must be different from current password");
        }

        user.setPassword(
                passwordEncoder.encode(request.getNewPassword()));

        userRepository.save(user);
    }

}