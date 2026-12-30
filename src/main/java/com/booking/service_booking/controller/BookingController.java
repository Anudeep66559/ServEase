package com.booking.service_booking.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import com.booking.service_booking.service.BookingService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.booking.service_booking.model.BookingStatus;
import com.booking.service_booking.dto.BookingRequest;
import com.booking.service_booking.dto.BookingResponse;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping
    public BookingResponse createBooking(@Valid @RequestBody BookingRequest request) {
        return bookingService.createBooking(request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<BookingResponse> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @GetMapping("/my-bookings")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<BookingResponse> getMyBookings() {
        return bookingService.getMyBookings();
    }

    @GetMapping("/provider")
    @PreAuthorize("hasRole('PROVIDER')")
    public List<BookingResponse> getProviderBookings() {
        return bookingService.getProviderBookings();
    }

    @GetMapping("/{id}")
    public BookingResponse getBookingById(@PathVariable int id) {
        return bookingService.getBookingById(id);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PutMapping("/{id}/cancel")
    public BookingResponse cancelBooking(@PathVariable int id) {
        return bookingService.cancelBooking(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROVIDER')")
    @PutMapping("/{id}/status")
    public BookingResponse updateBookingStatus(
            @PathVariable int id,
            @RequestParam BookingStatus status) {

        return bookingService.updateBookingStatus(id, status);
    }
}