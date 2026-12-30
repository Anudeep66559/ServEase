
package com.booking.service_booking.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.booking.service_booking.repository.BookingRepository;
import com.booking.service_booking.repository.CustomerRepository;
import com.booking.service_booking.repository.ServiceRepository;
import com.booking.service_booking.repository.ProviderRepository;

import com.booking.service_booking.dto.BookingRequest;
import com.booking.service_booking.dto.BookingResponse;

import com.booking.service_booking.model.Booking;
import com.booking.service_booking.model.BookingStatus;
import com.booking.service_booking.model.Customer;
import com.booking.service_booking.model.Service;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ServiceRepository serviceRepository;

    @Mock
    private ProviderRepository providerRepository;

    @InjectMocks
    private BookingService bookingService;

    // TEST 1: Reject duplicate booking

    @Test
    void shouldRejectDuplicateBooking() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "testcustomer@gmail.com", null));

        Customer customer = mock(Customer.class);
        Service service = mock(Service.class);

        when(service.isActive()).thenReturn(true);

        BookingRequest request = new BookingRequest();
        request.setServiceId(7);
        request.setBookingDate(LocalDate.of(2027, 3, 15));
        request.setBookingTime(LocalTime.of(11, 0));

        when(customerRepository.findByEmail("testcustomer@gmail.com"))
                .thenReturn(Optional.of(customer));

        when(serviceRepository.findByIdWithLock(7))
                .thenReturn(Optional.of(service));

        when(bookingRepository
                .existsByServiceAndBookingDateAndBookingTimeAndStatusNotIn(
                        service,
                        request.getBookingDate(),
                        request.getBookingTime(),
                        List.of(BookingStatus.CANCELLED, BookingStatus.REJECTED)))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(request));
    }

    // TEST 2: Successfully create booking

    @Test
    void shouldCreateBookingSuccessfully() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "testcustomer@gmail.com", null));

        Customer customer = mock(Customer.class);
        Service service = mock(Service.class);

        when(service.isActive()).thenReturn(true);

        BookingRequest request = new BookingRequest();
        request.setServiceId(7);
        request.setBookingDate(LocalDate.of(2027, 3, 20));
        request.setBookingTime(LocalTime.of(12, 0));

        when(customerRepository.findByEmail("testcustomer@gmail.com"))
                .thenReturn(Optional.of(customer));

        when(serviceRepository.findByIdWithLock(7))
                .thenReturn(Optional.of(service));

        when(bookingRepository
                .existsByServiceAndBookingDateAndBookingTimeAndStatusNotIn(
                        service,
                        request.getBookingDate(),
                        request.getBookingTime(),
                        List.of(BookingStatus.CANCELLED, BookingStatus.REJECTED)))
                .thenReturn(false);

        when(customer.getName()).thenReturn("Test Customer");
        when(service.getName()).thenReturn("Plumbing");
        when(service.getPrice()).thenReturn(500.0);

        when(bookingRepository.save(
                org.mockito.ArgumentMatchers.any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse response = bookingService.createBooking(request);

        assertNotNull(response);
        assertEquals("Test Customer", response.getCustomerName());
        assertEquals("Plumbing", response.getServiceName());
        assertEquals(BookingStatus.PENDING, response.getStatus());
    }

    // TEST 3: Successfully cancel pending booking

    @Test
    void shouldCancelPendingBooking() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "testcustomer@gmail.com", null));

        Booking booking = new Booking();

        Customer customer = mock(Customer.class);
        Service service = mock(Service.class);

        when(bookingRepository.findById(10))
                .thenReturn(Optional.of(booking));

        when(customer.getEmail()).thenReturn("testcustomer@gmail.com");
        when(customer.getName()).thenReturn("Test Customer");

        when(service.getName()).thenReturn("Plumbing");
        when(service.getPrice()).thenReturn(500.0);

        booking.setCustomer(customer);
        booking.setService(service);
        booking.setStatus(BookingStatus.PENDING);

        when(bookingRepository.save(booking))
                .thenReturn(booking);

        BookingResponse response = bookingService.cancelBooking(10);

        verify(bookingRepository).save(booking);

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(BookingStatus.CANCELLED, response.getStatus());
    }

    // Clear authentication after every test

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    // TEST 4: Reject cancellation by another customer

    @Test
    void shouldRejectCancellationByAnotherCustomer() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "anothercustomer@gmail.com", null));

        Booking booking = new Booking();
        Customer customer = mock(Customer.class);

        when(bookingRepository.findById(10))
                .thenReturn(Optional.of(booking));

        when(customer.getEmail())
                .thenReturn("testcustomer@gmail.com");

        booking.setCustomer(customer);
        booking.setStatus(BookingStatus.PENDING);

        assertThrows(
                org.springframework.security.access.AccessDeniedException.class,
                () -> bookingService.cancelBooking(10));

        verify(bookingRepository, never()).save(booking);
    }

    // TEST 5: Accept pending booking

    @Test
    void shouldAcceptPendingBooking() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "ravi2@gmail.com", null));

        Booking booking = new Booking();
        Customer customer = mock(Customer.class);
        Service service = mock(Service.class);

        com.booking.service_booking.model.Provider provider = mock(com.booking.service_booking.model.Provider.class);

        when(bookingRepository.findById(10))
                .thenReturn(Optional.of(booking));

        when(providerRepository.findByEmail("ravi2@gmail.com"))
                .thenReturn(Optional.of(provider));

        when(provider.getId()).thenReturn(2);
        when(service.getProvider()).thenReturn(provider);

        when(customer.getName()).thenReturn("Test Customer");
        when(service.getName()).thenReturn("Plumbing");
        when(service.getPrice()).thenReturn(500.0);

        booking.setCustomer(customer);
        booking.setService(service);
        booking.setStatus(BookingStatus.PENDING);

        when(bookingRepository.save(booking))
                .thenReturn(booking);

        BookingResponse response = bookingService.updateBookingStatus(10, BookingStatus.ACCEPTED);

        assertEquals(BookingStatus.ACCEPTED, response.getStatus());
        assertEquals(BookingStatus.ACCEPTED, booking.getStatus());

        verify(bookingRepository).save(booking);
    }

    // TEST 6: Reject completing pending booking

    @Test
    void shouldRejectCompletingPendingBooking() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "ravi2@gmail.com", null));

        Booking booking = new Booking();
        Customer customer = mock(Customer.class);
        Service service = mock(Service.class);

        com.booking.service_booking.model.Provider provider = mock(com.booking.service_booking.model.Provider.class);

        when(bookingRepository.findById(10))
                .thenReturn(Optional.of(booking));

        when(providerRepository.findByEmail("ravi2@gmail.com"))
                .thenReturn(Optional.of(provider));

        when(provider.getId()).thenReturn(2);
        when(service.getProvider()).thenReturn(provider);

        booking.setCustomer(customer);
        booking.setService(service);
        booking.setStatus(BookingStatus.PENDING);

        assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.updateBookingStatus(
                        10, BookingStatus.COMPLETED));

        assertEquals(BookingStatus.PENDING, booking.getStatus());
        verify(bookingRepository, never()).save(booking);
    }

    // TEST 7: Complete accepted booking

    @Test
    void shouldCompleteAcceptedBooking() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "ravi2@gmail.com", null));

        Booking booking = new Booking();
        Customer customer = mock(Customer.class);
        Service service = mock(Service.class);

        com.booking.service_booking.model.Provider provider = mock(com.booking.service_booking.model.Provider.class);

        when(bookingRepository.findById(10))
                .thenReturn(Optional.of(booking));

        when(providerRepository.findByEmail("ravi2@gmail.com"))
                .thenReturn(Optional.of(provider));

        when(provider.getId()).thenReturn(2);
        when(service.getProvider()).thenReturn(provider);

        when(customer.getName()).thenReturn("Test Customer");
        when(service.getName()).thenReturn("Plumbing");
        when(service.getPrice()).thenReturn(500.0);

        booking.setCustomer(customer);
        booking.setService(service);
        booking.setStatus(BookingStatus.ACCEPTED);

        when(bookingRepository.save(booking))
                .thenReturn(booking);

        BookingResponse response = bookingService.updateBookingStatus(10, BookingStatus.COMPLETED);

        assertEquals(BookingStatus.COMPLETED, response.getStatus());
        assertEquals(BookingStatus.COMPLETED, booking.getStatus());

        verify(bookingRepository).save(booking);
    }

    // TEST 8: Reject updating another provider's booking

    @Test
    void shouldRejectUpdatingAnotherProvidersBooking() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "ravi2@gmail.com", null));

        Booking booking = new Booking();
        Customer customer = mock(Customer.class);
        Service service = mock(Service.class);

        com.booking.service_booking.model.Provider anotherProvider = mock(
                com.booking.service_booking.model.Provider.class);

        com.booking.service_booking.model.Provider loggedInProvider = mock(
                com.booking.service_booking.model.Provider.class);

        when(bookingRepository.findById(10))
                .thenReturn(Optional.of(booking));

        when(providerRepository.findByEmail("ravi2@gmail.com"))
                .thenReturn(Optional.of(loggedInProvider));

        when(loggedInProvider.getId()).thenReturn(2);
        when(anotherProvider.getId()).thenReturn(3);
        when(service.getProvider()).thenReturn(anotherProvider);

        booking.setCustomer(customer);
        booking.setService(service);
        booking.setStatus(BookingStatus.PENDING);

        assertThrows(
                org.springframework.security.access.AccessDeniedException.class,
                () -> bookingService.updateBookingStatus(
                        10, BookingStatus.ACCEPTED));

        assertEquals(BookingStatus.PENDING, booking.getStatus());
        verify(bookingRepository, never()).save(booking);
    }
}
