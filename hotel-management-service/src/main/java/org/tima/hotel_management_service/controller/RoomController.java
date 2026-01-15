package org.tima.hotel_management_service.controller;

import lombok.RequiredArgsConstructor;
import org.tima.hotel_management_service.dto.AvailabilityRequest;
import org.tima.hotel_management_service.entity.Room;
import org.tima.hotel_management_service.service.RoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {
    private final RoomService roomService;

    @GetMapping
    public ResponseEntity<List<Room>> getAllRooms() {
        return ResponseEntity.ok(roomService.getAllRooms());
    }

    @GetMapping("/recommend")
    public ResponseEntity<List<Room>> getRecommendedRooms() {
        return ResponseEntity.ok(roomService.getRecommendedRooms());
    }

    @GetMapping("/available")
    public ResponseEntity<List<Room>> getAvailableRooms() {
        return ResponseEntity.ok(roomService.getAvailableRooms());
    }

    @PostMapping
    public ResponseEntity<Room> createRoom(@RequestBody Room room) {
        return ResponseEntity.ok(roomService.createRoom(room));
    }

    @PostMapping("/{id}/confirm-availability")
    public ResponseEntity<Boolean> confirmAvailability(
            @PathVariable Long id,
            @RequestBody AvailabilityRequest request) {
        boolean available = roomService.checkAndBlockRoom(id, request);
        return ResponseEntity.ok(available);
    }

    @PostMapping("/{id}/release")
    public ResponseEntity<Void> releaseRoom(@PathVariable Long id) {
        roomService.releaseRoom(id);
        return ResponseEntity.ok().build();
    }
}