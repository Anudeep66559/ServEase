package com.booking.service_booking.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.booking.service_booking.model.BookingStatus;

public class BookingResponse {

    private Integer bookingId;
    private String customerName;
    private String serviceName;
    private double price;
    private LocalDate bookingDate;
    private LocalTime bookingTime;
    private BookingStatus status;

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public LocalTime getBookingTime() {
        return bookingTime;
    }

    public void setBookingTime(LocalTime bookingTime) {
        this.bookingTime = bookingTime;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public BookingResponse() {
    }

    public BookingResponse(Integer bookingId, String customerName,
            String serviceName, double price,
            LocalDate bookingDate, LocalTime bookingTime,
            BookingStatus status) {

        this.bookingId = bookingId;
        this.customerName = customerName;
        this.serviceName = serviceName;
        this.price = price;
        this.bookingDate = bookingDate;
        this.bookingTime = bookingTime;
        this.status = status;
    }

    // Generate getters and setters for all fields.
}