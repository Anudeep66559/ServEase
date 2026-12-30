package com.booking.service_booking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.booking.service_booking")
public class ServiceBookingApplication {

	public static void main(String[] args) {
		SpringApplication.run(ServiceBookingApplication.class, args);
	}
}