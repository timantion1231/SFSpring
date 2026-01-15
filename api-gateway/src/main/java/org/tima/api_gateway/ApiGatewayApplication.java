package org.tima.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class ApiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}

	@GetMapping("/health")
	public String health() {
		return "API Gateway is UP!";
	}

	@GetMapping("/")
	public String home() {
		return "Welcome to Hotel Booking API Gateway\n\n" +
				"Available routes:\n" +
				"  - /api/hotels/** -> Hotel Service\n" +
				"  - /api/bookings/** -> Booking Service\n" +
				"  - /api/users/** -> Booking Service (Users)\n" +
				"  - /health -> Gateway health check";
	}
}