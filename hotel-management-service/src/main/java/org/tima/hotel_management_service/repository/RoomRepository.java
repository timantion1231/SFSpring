package org.tima.hotel_management_service.repository;

import org.tima.hotel_management_service.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {
}