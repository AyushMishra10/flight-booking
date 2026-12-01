package com.airline.flight_search_service.service;


import com.airline.flight_search_service.domain.FareType;
import com.airline.flight_search_service.dto.FareResponse;
import com.airline.flight_search_service.dto.FlightResponse;
import com.airline.flight_search_service.entity.Fare;
import com.airline.flight_search_service.entity.Flight;
import com.airline.flight_search_service.repository.FlightRepository;
import org.jspecify.annotations.NullMarked;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@NullMarked
public class FlightSearchService {

    private final FlightRepository flightRepository;

    public FlightSearchService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    public List<FlightResponse> searchFlights(String origin, String destination) {
        List<Flight> flights = flightRepository.findByOriginIgnoreCaseAndDestinationIgnoreCase(
                origin.trim(),
                destination.trim()
        );

        return flights.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private FlightResponse mapToResponse(Flight flight) {
        List<FareResponse> fareDtos = (flight.getFares() == null ? List.<Fare>of() : flight.getFares()).stream()
                .map(fare -> new FareResponse(
                        fare.getId(),
                        fare.getFareType(),
                        fare.getPrice(),
                        fare.getBaggageAllowanceKg(),
                        Boolean.TRUE.equals(fare.getIsRefundable())
                ))
                .toList();

        return new FlightResponse(
                flight.getId(),
                flight.getFlightNumber(),
                flight.getOrigin(),
                flight.getDestination(),
                flight.getDepartureTime(),
                fareDtos
        );
    }

    public void seedData() {
        if (flightRepository.count() == 0) {
            // 1. Create Flight 1
            Flight flight1 = new Flight();
            flight1.setFlightNumber("AA101");
            flight1.setOrigin("KUL");
            flight1.setDestination("DMK");
            flight1.setDepartureTime(LocalDateTime.now().plusDays(2));
            flight1.setAvailableSeats(45);

            flight1.setFares(defaultFaresFor(flight1));

            // 2. Create Flight 2
            Flight flight2 = new Flight();
            flight2.setFlightNumber("AA102");
            flight2.setOrigin("KUL");
            flight2.setDestination("DMK");
            flight2.setDepartureTime(LocalDateTime.now().plusDays(2).plusHours(4));
            flight2.setAvailableSeats(12);

            flight2.setFares(defaultFaresFor(flight2));

            // Save all (CascadeType.ALL in Flight entity saves the Fares automatically!)
            flightRepository.saveAll(List.of(flight1, flight2));
            return;
        }

        for (Flight flight : flightRepository.findByOriginIgnoreCaseAndDestinationIgnoreCase("KUL", "DMK")) {
            List<Fare> defaultFares = defaultFaresFor(flight);
            List<Fare> fares = new ArrayList<>(flight.getFares() == null ? List.of() : flight.getFares());

            for (Fare defaultFare : defaultFares) {
                boolean fareExists = fares.stream()
                        .anyMatch(fare -> fare.getFareType() == defaultFare.getFareType());
                if (!fareExists) {
                    fares.add(defaultFare);
                }
            }

            if (fares.size() != (flight.getFares() == null ? 0 : flight.getFares().size())) {
                flight.setFares(fares);
                flightRepository.save(flight);
            }
        }
    }

    private List<Fare> defaultFaresFor(Flight flight) {
        if ("AA101".equals(flight.getFlightNumber())) {
            return List.of(
                    new Fare(null, FareType.LITE, new BigDecimal("150.00"), 0, false, flight),
                    new Fare(null, FareType.FLEX, new BigDecimal("220.00"), 20, true, flight),
                    new Fare(null, FareType.BUSINESS, new BigDecimal("450.00"), 40, true, flight)
            );
        }
        if ("AA102".equals(flight.getFlightNumber())) {
            return List.of(
                    new Fare(null, FareType.LITE, new BigDecimal("180.50"), 0, false, flight),
                    new Fare(null, FareType.FLEX, new BigDecimal("250.00"), 20, true, flight)
            );
        }
        return List.of();
    }
}