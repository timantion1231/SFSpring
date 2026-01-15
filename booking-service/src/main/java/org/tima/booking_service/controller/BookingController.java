package org.tima.booking_service.controller;

import lombok.RequiredArgsConstructor;
import org.tima.booking_service.dto.BookingRequest;
import org.tima.booking_service.dto.BookingResponse;
import org.tima.booking_service.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @RequestBody BookingRequest request,
            @RequestParam(required = false) Long userId) {
        Long user = userId != null ? userId : 1L;
        return ResponseEntity.ok(bookingService.createBooking(request, user));
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> getUserBookings(
            @RequestParam(required = false) Long userId) {
        Long user = userId != null ? userId : 1L;
        return ResponseEntity.ok(bookingService.getUserBookings(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBookingById(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getBookingById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long id) {
        bookingService.cancelBooking(id);
        return ResponseEntity.ok().build();
    }
}