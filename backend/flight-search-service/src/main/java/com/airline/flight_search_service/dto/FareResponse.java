package com.airline.flight_search_service.dto;

import com.airline.flight_search_service.domain.FareType;

import java.math.BigDecimal;

public record FareResponse(
    String id,
    FareType fareType,
    BigDecimal price,
    Integer baggageAllowanceKg,
    boolean isRefundable
) {}
