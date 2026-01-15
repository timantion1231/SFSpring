package org.tima.hotel_management_service.dto;

import lombok.Data;

@Data
public class RoomDto {
    private Long id;
    private Long hotelId;
    private String number;
    private boolean available;
    private int timesBooked;
}