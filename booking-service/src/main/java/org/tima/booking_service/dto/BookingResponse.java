package org.tima.booking_service.dto;

import lombok.Data;
import org.tima.booking_service.model.BookingStatus;
import java.time.LocalDate;

@Data
public class BookingResponse {
    private Long id;
    private Long userId;
    private Long roomId;
    private LocalDate startDate;
    private LocalDate endDate;
    private BookingStatus status;
    private LocalDate createdAt;
    private String requestId;
}