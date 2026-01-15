package org.tima.booking_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class BookingServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(BookingServiceApplication.class, args);
	}

	@GetMapping("/health")
	public String health() {
		return "Booking Service is UP!";
	}

	@GetMapping("/")
	public String home() {
		return "Welcome to Booking Service";
	}
}