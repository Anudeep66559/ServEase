
package com.booking.service_booking.service;

import org.springframework.stereotype.Service;
import java.util.List;

import com.booking.service_booking.model.Booking;
import com.booking.service_booking.model.BookingStatus;
import com.booking.service_booking.model.Customer;
import com.booking.service_booking.repository.BookingRepository;
import com.booking.service_booking.repository.CustomerRepository;
import com.booking.service_booking.repository.ServiceRepository;
import com.booking.service_booking.exception.ResourceNotFoundException;
import com.booking.service_booking.dto.BookingRequest;
import com.booking.service_booking.dto.BookingResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import com.booking.service_booking.repository.ProviderRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final ServiceRepository serviceRepository;
    private final ProviderRepository providerRepository;

    public BookingService(
            BookingRepository bookingRepository,
            CustomerRepository customerRepository,
            ServiceRepository serviceRepository,
            ProviderRepository providerRepository) {

        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.serviceRepository = serviceRepository;
        this.providerRepository = providerRepository;
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer profile not found"));

        com.booking.service_booking.model.Service service = serviceRepository.findByIdWithLock(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Service not found"));

        // Check whether the service is active
        if (!service.isActive()) {
            throw new IllegalArgumentException(
                    "This service is currently unavailable");
        }

        // Check whether the selected time slot is already booked
        boolean alreadyBooked = bookingRepository.existsByServiceAndBookingDateAndBookingTimeAndStatusNotIn(
                service,
                request.getBookingDate(),
                request.getBookingTime(),
                List.of(BookingStatus.CANCELLED, BookingStatus.REJECTED));

        if (alreadyBooked) {
            throw new IllegalArgumentException(
                    "This service is already booked for the selected date and time");
        }

        // Create booking
        Booking booking = new Booking();

        booking.setCustomer(customer);
        booking.setService(service);
        booking.setBookingDate(request.getBookingDate());
        booking.setBookingTime(request.getBookingTime());
        booking.setStatus(BookingStatus.PENDING);

        Booking savedBooking = bookingRepository.save(booking);

        return new BookingResponse(
                savedBooking.getId(),
                savedBooking.getCustomer().getName(),
                savedBooking.getService().getName(),
                savedBooking.getService().getPrice(),
                savedBooking.getBookingDate(),
                savedBooking.getBookingTime(),
                savedBooking.getStatus());
    }

    public List<BookingResponse> getAllBookings() {

        List<Booking> bookings = bookingRepository.findAll();

        return bookings.stream()
                .map(booking -> new BookingResponse(
                        booking.getId(),
                        booking.getCustomer().getName(),
                        booking.getService().getName(),
                        booking.getService().getPrice(),
                        booking.getBookingDate(),
                        booking.getBookingTime(),
                        booking.getStatus()))
                .toList();
    }

    public BookingResponse getBookingById(int id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        boolean isProvider = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_PROVIDER"));

        if (isProvider) {

            com.booking.service_booking.model.Provider provider = providerRepository.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Provider profile not found"));

            if (booking.getService().getProvider() == null ||
                    !booking.getService().getProvider().getId()
                            .equals(provider.getId())) {

                throw new AccessDeniedException(
                        "You are not allowed to view this booking");
            }
        }

        if (!isAdmin && !isProvider &&
                !booking.getCustomer().getEmail().equals(email)) {

            throw new AccessDeniedException(
                    "You are not allowed to view this booking");
        }

        return new BookingResponse(
                booking.getId(),
                booking.getCustomer().getName(),
                booking.getService().getName(),
                booking.getService().getPrice(),
                booking.getBookingDate(),
                booking.getBookingTime(),
                booking.getStatus());
    }

    public BookingResponse cancelBooking(int id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found"));

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        if (!booking.getCustomer().getEmail().equals(email)) {
            throw new AccessDeniedException(
                    "You are not allowed to cancel this booking");
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending bookings can be cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        Booking savedBooking = bookingRepository.save(booking);

        return new BookingResponse(
                savedBooking.getId(),
                savedBooking.getCustomer().getName(),
                savedBooking.getService().getName(),
                savedBooking.getService().getPrice(),
                savedBooking.getBookingDate(),
                savedBooking.getBookingTime(),
                savedBooking.getStatus());
    }

    public BookingResponse updateBookingStatus(int id, BookingStatus status) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {

            com.booking.service_booking.model.Provider provider = providerRepository.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Provider profile not found"));

            if (booking.getService().getProvider() == null ||
                    !booking.getService().getProvider().getId()
                            .equals(provider.getId())) {

                throw new AccessDeniedException(
                        "You cannot update bookings for another provider's service");
            }
        }

        if (booking.getStatus() == BookingStatus.CANCELLED ||
                booking.getStatus() == BookingStatus.REJECTED ||
                booking.getStatus() == BookingStatus.COMPLETED) {

            throw new IllegalArgumentException(
                    "This booking can no longer be updated");
        }

        if (booking.getStatus() == BookingStatus.PENDING &&
                status == BookingStatus.COMPLETED) {

            throw new IllegalArgumentException(
                    "A pending booking cannot be completed");
        }

        if (booking.getStatus() == BookingStatus.ACCEPTED &&
                status != BookingStatus.COMPLETED) {

            throw new IllegalArgumentException(
                    "An accepted booking can only be marked as completed");
        }

        if (booking.getStatus() == BookingStatus.PENDING &&
                status != BookingStatus.ACCEPTED &&
                status != BookingStatus.REJECTED) {

            throw new IllegalArgumentException(
                    "A pending booking can only be accepted or rejected");
        }

        booking.setStatus(status);

        Booking savedBooking = bookingRepository.save(booking);

        return new BookingResponse(
                savedBooking.getId(),
                savedBooking.getCustomer().getName(),
                savedBooking.getService().getName(),
                savedBooking.getService().getPrice(),
                savedBooking.getBookingDate(),
                savedBooking.getBookingTime(),
                savedBooking.getStatus());
    }

    public List<BookingResponse> getMyBookings() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        List<Booking> bookings = bookingRepository.findByCustomer_Email(email);

        return bookings.stream()
                .map(booking -> new BookingResponse(
                        booking.getId(),
                        booking.getCustomer().getName(),
                        booking.getService().getName(),
                        booking.getService().getPrice(),
                        booking.getBookingDate(),
                        booking.getBookingTime(),
                        booking.getStatus()))
                .toList();
    }

    public List<BookingResponse> getProviderBookings() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        List<Booking> bookings = bookingRepository.findByService_Provider_Email(email);

        return bookings.stream()
                .map(booking -> new BookingResponse(
                        booking.getId(),
                        booking.getCustomer().getName(),
                        booking.getService().getName(),
                        booking.getService().getPrice(),
                        booking.getBookingDate(),
                        booking.getBookingTime(),
                        booking.getStatus()))
                .toList();
    }
}
