
package com.booking.service_booking.service;

import org.springframework.stereotype.Service;

import com.booking.service_booking.dto.DashboardResponse;
import com.booking.service_booking.model.Role;
import com.booking.service_booking.model.BookingStatus;

import com.booking.service_booking.repository.UserRepository;
import com.booking.service_booking.repository.CustomerRepository;
import com.booking.service_booking.repository.ProviderRepository;
import com.booking.service_booking.repository.ServiceRepository;
import com.booking.service_booking.repository.BookingRepository;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final ProviderRepository providerRepository;
    private final ServiceRepository serviceRepository;
    private final BookingRepository bookingRepository;

    public DashboardService(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            ProviderRepository providerRepository,
            ServiceRepository serviceRepository,
            BookingRepository bookingRepository) {

        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.providerRepository = providerRepository;
        this.serviceRepository = serviceRepository;
        this.bookingRepository = bookingRepository;
    }

    public DashboardResponse getDashboardStatistics() {

        long totalUsers = userRepository.count();

        long totalCustomers = userRepository.countByRole(Role.CUSTOMER);
        long totalProviders = userRepository.countByRole(Role.PROVIDER);

        long totalServices = serviceRepository.count();
        long activeServices = serviceRepository.countByActiveTrue();
        long inactiveServices = serviceRepository.countByActiveFalse();

        long totalBookings = bookingRepository.count();

        long pendingBookings = bookingRepository.countByStatus(BookingStatus.PENDING);

        long acceptedBookings = bookingRepository.countByStatus(BookingStatus.ACCEPTED);

        long rejectedBookings = bookingRepository.countByStatus(BookingStatus.REJECTED);

        long completedBookings = bookingRepository.countByStatus(BookingStatus.COMPLETED);

        long cancelledBookings = bookingRepository.countByStatus(BookingStatus.CANCELLED);

        return new DashboardResponse(
                totalUsers,
                totalCustomers,
                totalProviders,
                totalServices,
                activeServices,
                inactiveServices,
                totalBookings,
                pendingBookings,
                acceptedBookings,
                rejectedBookings,
                completedBookings,
                cancelledBookings);
    }
}
