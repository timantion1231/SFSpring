package org.tima.hotel_management_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/health")
    public String health() {
        return "Hotel Service is UP!";
    }

    @GetMapping("/")
    public String home() {
        return "Welcome to Hotel Management Service";
    }
}