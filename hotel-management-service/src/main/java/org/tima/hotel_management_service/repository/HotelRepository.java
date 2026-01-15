package org.tima.hotel_management_service.repository;

import org.tima.hotel_management_service.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelRepository extends JpaRepository<Hotel, Long> {
}