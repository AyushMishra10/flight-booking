package com.airline.flight_search_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "flights")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Flight {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;

    private String flightNumber;
    private String origin;
    private String destination;
    private LocalDateTime departureTime;
    private Integer availableSeats;

    // One Flight has Many Fares.
    // "mappedBy = flight" means the Fare table holds the foreign key.
    @OneToMany(mappedBy = "flight", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Fare> fares;


}
