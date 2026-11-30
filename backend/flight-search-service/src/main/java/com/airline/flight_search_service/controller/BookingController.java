package com.airline.flight_search_service.controller;

import com.airline.flight_search_service.dto.SeatLockRequest;
import com.airline.flight_search_service.dto.SeatLockResponse;
import com.airline.flight_search_service.dto.SeatReleaseResponse;
import com.airline.flight_search_service.service.BookingService;
import org.jspecify.annotations.NullMarked;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
@NullMarked
public class BookingController {

    private BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/lockSeat")
    public SeatLockResponse lockSeat(@RequestBody SeatLockRequest seatLockRequest){
        return bookingService.lockSeat(seatLockRequest.flightId(),
                seatLockRequest.seatNumber(), seatLockRequest.userId());
    }

    @DeleteMapping("/lockSeat")
    public SeatReleaseResponse releaseSeat(@RequestParam String flightId,
                                           @RequestParam String seatNumber,
                                           @RequestParam String userId) {
        return bookingService.releaseSeat(flightId, seatNumber, userId);
    }
}
