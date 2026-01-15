package org.tima.hotel_management_service.service;

import lombok.RequiredArgsConstructor;
import org.tima.hotel_management_service.dto.AvailabilityRequest;
import org.tima.hotel_management_service.entity.Room;
import org.tima.hotel_management_service.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomService {
    private final RoomRepository roomRepository;

    private final Map<Long, String> roomLocks = new HashMap<>();

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public List<Room> getAvailableRooms() {
        return roomRepository.findAll().stream()
                .filter(Room::isAvailable)
                .collect(Collectors.toList());
    }

    public List<Room> getRecommendedRooms() {
        return roomRepository.findAll().stream()
                .filter(Room::isAvailable)
                .sorted(Comparator.comparingInt(Room::getTimesBooked)
                        .thenComparing(Room::getId))
                .collect(Collectors.toList());
    }

    public Room createRoom(Room room) {
        return roomRepository.save(room);
    }

    @Transactional
    public boolean checkAndBlockRoom(Long roomId, AvailabilityRequest request) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        if (roomLocks.containsKey(roomId)) {
            if (roomLocks.get(roomId).equals(request.getRequestId())) {
                return true;
            }
            return false;
        }

        roomLocks.put(roomId, request.getRequestId());

        return true;
    }

    @Transactional
    public void releaseRoom(Long roomId) {
        roomLocks.remove(roomId);
    }

    @Transactional
    public void confirmBooking(Long roomId, String requestId) {
        if (roomLocks.containsKey(roomId) && roomLocks.get(roomId).equals(requestId)) {
            Room room = roomRepository.findById(roomId).orElseThrow();
            room.setTimesBooked(room.getTimesBooked() + 1);
            roomRepository.save(room);

            roomLocks.remove(roomId);
        }
    }
}