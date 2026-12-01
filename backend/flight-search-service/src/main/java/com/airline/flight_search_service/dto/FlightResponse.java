package com.airline.flight_search_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record FlightResponse(
        String id, String flightNumber, String origin, String destination,
        LocalDateTime departureTime,
        List<FareResponse> fares)
{}
