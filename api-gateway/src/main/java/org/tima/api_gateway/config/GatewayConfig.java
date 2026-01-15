package org.tima.api_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("booking-service", r -> r
                        .path("/api/bookings/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://booking-service"))
                .route("hotel-service", r -> r
                        .path("/api/hotels/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://hotel-service"))
                .route("user-service", r -> r
                        .path("/api/users/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://booking-service"))
                .build();
    }
}