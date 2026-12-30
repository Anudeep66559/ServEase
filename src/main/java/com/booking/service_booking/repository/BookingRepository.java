package com.booking.service_booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.booking.service_booking.model.BookingStatus;
import com.booking.service_booking.model.Service;
import com.booking.service_booking.model.Booking;

public interface BookingRepository extends JpaRepository<Booking, Integer> {

    boolean existsByServiceAndBookingDateAndBookingTimeAndStatusNotIn(
            Service service,
            LocalDate bookingDate,
            LocalTime bookingTime,
            List<BookingStatus> statuses);

    List<Booking> findByCustomer_Email(String email);

    List<Booking> findByService_Provider_Email(String email);

    boolean existsByCustomer_Email(String email);

    boolean existsByService_Provider_Email(String email);

    boolean existsByService_Id(Integer serviceId);

    long countByStatus(BookingStatus status);
}