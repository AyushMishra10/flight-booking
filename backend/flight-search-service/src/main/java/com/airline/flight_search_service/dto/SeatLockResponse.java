package com.airline.flight_search_service.dto;

public record SeatLockResponse(boolean success, String message, long ttlSeconds) {}
