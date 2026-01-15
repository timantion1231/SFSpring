package org.tima.booking_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class CompensationService {
    private final RestTemplate restTemplate;

    public void releaseRoom(Long roomId) {
        try {
            String hotelServiceUrl = "http://localhost:8081/api/rooms/" + roomId + "/release";
            restTemplate.postForObject(hotelServiceUrl, null, Void.class);
        } catch (Exception e) {
            System.err.println("Failed to release room " + roomId + ": " + e.getMessage());
        }
    }
}