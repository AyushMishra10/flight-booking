package com.airline.flight_search_service.dto;

public record SeatLockRequest(String flightId, String seatNumber, String userId) {}
