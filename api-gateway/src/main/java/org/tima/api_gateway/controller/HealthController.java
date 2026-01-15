package org.tima.api_gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/actuator/health")
    public String actuatorHealth() {
        return "{\"status\":\"UP\"}";
    }
}