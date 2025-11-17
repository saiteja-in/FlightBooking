package com.flightplanner.reservation.repository;

import com.flightplanner.reservation.entity.Flight;
import com.flightplanner.reservation.entity.enums.FlightStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    List<Flight> findByStatusOrderByScheduleDateAsc(FlightStatus status);

    List<Flight> findByOriginCityIgnoreCaseAndDestinationCityIgnoreCaseAndScheduleDateAndStatusAndAvailableSeatsGreaterThanEqual(
            String originCity,
            String destinationCity,
            LocalDate scheduleDate,
            FlightStatus status,
            Integer seats
    );
}


