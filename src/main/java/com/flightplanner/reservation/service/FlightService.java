package com.flightplanner.reservation.service;

import com.flightplanner.reservation.dto.FlightRequest;
import com.flightplanner.reservation.entity.Flight;

import java.time.LocalDate;
import java.util.List;

public interface FlightService {

    Flight createFlight(FlightRequest request);

    Flight updateFlight(Long flightId, FlightRequest request);

    Flight fetchFlight(Long flightId);

    List<Flight> listActiveFlights();

    List<Flight> searchFlights(String originCity, String destinationCity, LocalDate scheduleDate);

    void adjustInventory(Long flightId, int seatsDelta);
}


