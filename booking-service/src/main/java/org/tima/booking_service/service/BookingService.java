package org.tima.booking_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.tima.booking_service.dto.BookingRequest;
import org.tima.booking_service.dto.BookingResponse;
import org.tima.booking_service.entity.Booking;
import org.tima.booking_service.entity.User;
import org.tima.booking_service.model.BookingStatus;
import org.tima.booking_service.repository.BookingRepository;
import org.tima.booking_service.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final RestTemplate restTemplate;
    private final RetryTemplate retryTemplate;
    private final CompensationService compensationService;

    @Transactional
    public BookingResponse createBooking(BookingRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String requestId = UUID.randomUUID().toString();

        if (bookingRepository.findByRequestId(requestId).isPresent()) {
            throw new RuntimeException("Duplicate request");
        }

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setRoomId(request.getRoomId());
        booking.setStartDate(request.getStartDate());
        booking.setEndDate(request.getEndDate());
        booking.setStatus(BookingStatus.PENDING);
        booking.setRequestId(requestId);
        booking.setCreatedAt(LocalDate.now());

        Booking savedBooking = bookingRepository.save(booking);

        try {
            String hotelServiceUrl = "http://localhost:8081/api/rooms/" + request.getRoomId() + "/confirm-availability";

            HotelAvailabilityRequest availabilityRequest = new HotelAvailabilityRequest();
            availabilityRequest.setStartDate(request.getStartDate());
            availabilityRequest.setEndDate(request.getEndDate());
            availabilityRequest.setRequestId(requestId);

            Boolean isAvailable = retryTemplate.execute(context ->
                    restTemplate.postForObject(hotelServiceUrl, availabilityRequest, Boolean.class)
            );

            if (Boolean.TRUE.equals(isAvailable)) {
                savedBooking.setStatus(BookingStatus.CONFIRMED);
            } else {
                savedBooking.setStatus(BookingStatus.CANCELLED);
                throw new RuntimeException("Room not available");
            }

            bookingRepository.save(savedBooking);

            return convertToResponse(savedBooking);

        } catch (Exception e) {
            savedBooking.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(savedBooking);

            compensationService.releaseRoom(request.getRoomId());

            throw new RuntimeException("Booking failed: " + e.getMessage());
        }
    }

    public List<BookingResponse> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public BookingResponse getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));
        return convertToResponse(booking);
    }

    @Transactional
    public void cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            compensationService.releaseRoom(booking.getRoomId());
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }

    private BookingResponse convertToResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setUserId(booking.getUser().getId());
        response.setRoomId(booking.getRoomId());
        response.setStartDate(booking.getStartDate());
        response.setEndDate(booking.getEndDate());
        response.setStatus(booking.getStatus());
        response.setCreatedAt(booking.getCreatedAt());
        response.setRequestId(booking.getRequestId());
        return response;
    }

    private static class HotelAvailabilityRequest {
        private LocalDate startDate;
        private LocalDate endDate;
        private String requestId;

        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        public String getRequestId() { return requestId; }
        public void setRequestId(String requestId) { this.requestId = requestId; }
    }
}