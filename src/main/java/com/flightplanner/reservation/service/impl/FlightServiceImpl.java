package com.flightplanner.reservation.service.impl;

import com.flightplanner.reservation.dto.FlightRequest;
import com.flightplanner.reservation.entity.Flight;
import com.flightplanner.reservation.entity.enums.FlightStatus;
import com.flightplanner.reservation.exception.BusinessValidationException;
import com.flightplanner.reservation.exception.ResourceNotFoundException;
import com.flightplanner.reservation.repository.FlightRepository;
import com.flightplanner.reservation.service.FlightService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;

    public FlightServiceImpl(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    @Override
    public Flight createFlight(FlightRequest request) {
        Flight flight = mapRequestToEntity(new Flight(), request);
        flight.setAvailableSeats(request.getTotalSeats());
        flight.setStatus(FlightStatus.SCHEDULED);
        return flightRepository.save(flight);
    }

    @Override
    public Flight updateFlight(Long flightId, FlightRequest request) {
        Flight flight = fetchFlight(flightId);
        mapRequestToEntity(flight, request);
        if (flight.getAvailableSeats() > flight.getTotalSeats()) {
            flight.setAvailableSeats(flight.getTotalSeats());
        }
        return flightRepository.save(flight);
    }

    @Override
    public Flight fetchFlight(Long flightId) {
        return flightRepository
                .findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight %d not found".formatted(flightId)));
    }

    @Override
    public List<Flight> listActiveFlights() {
        return flightRepository.findByStatusOrderByScheduleDateAsc(FlightStatus.SCHEDULED);
    }

    @Override
    public List<Flight> searchFlights(String originCity, String destinationCity, LocalDate scheduleDate) {
        return flightRepository
                .findByOriginCityIgnoreCaseAndDestinationCityIgnoreCaseAndScheduleDateAndStatusAndAvailableSeatsGreaterThanEqual(
                        originCity,
                        destinationCity,
                        scheduleDate,
                        FlightStatus.SCHEDULED,
                        1
                );
    }

    @Override
    @Transactional
    public void adjustInventory(Long flightId, int seatsDelta) {
        Flight flight = fetchFlight(flightId);
        int updatedSeats = flight.getAvailableSeats() + seatsDelta;
        if (updatedSeats < 0 || updatedSeats > flight.getTotalSeats()) {
            throw new BusinessValidationException("Seat adjustment invalid for flight %d".formatted(flightId));
        }
        flight.setAvailableSeats(updatedSeats);
        flightRepository.save(flight);
    }

    private Flight mapRequestToEntity(Flight flight, FlightRequest request) {
        flight.setFlightNumber(request.getFlightNumber());
        flight.setAirlineName(request.getAirlineName());
        flight.setOriginCity(request.getOriginCity());
        flight.setDestinationCity(request.getDestinationCity());
        flight.setScheduleDate(request.getScheduleDate());
        flight.setDepartureTime(request.getDepartureTime());
        flight.setArrivalTime(request.getArrivalTime());
        flight.setBaseFare(request.getBaseFare());
        flight.setTotalSeats(request.getTotalSeats());
        if (flight.getAvailableSeats() == null) {
            flight.setAvailableSeats(request.getTotalSeats());
        }
        return flight;
    }
}


