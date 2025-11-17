package com.flightplanner.reservation.api;

import com.flightplanner.reservation.dto.FlightRequest;
import com.flightplanner.reservation.dto.FlightResponse;
import com.flightplanner.reservation.entity.Flight;
import com.flightplanner.reservation.service.FlightService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/flights")
public class FlightManagementController {

    private final FlightService flightService;

    public FlightManagementController(FlightService flightService) {
        this.flightService = flightService;
    }

    @PostMapping
    public ResponseEntity<FlightResponse> createFlight(@Valid @RequestBody FlightRequest request) {
        Flight flight = flightService.createFlight(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(flight));
    }

    @PutMapping("/{flightId}")
    public ResponseEntity<FlightResponse> updateFlight(@PathVariable Long flightId, @Valid @RequestBody FlightRequest request) {
        Flight flight = flightService.updateFlight(flightId, request);
        return ResponseEntity.ok(toResponse(flight));
    }

    @GetMapping("/{flightId}")
    public ResponseEntity<FlightResponse> getFlight(@PathVariable Long flightId) {
        return ResponseEntity.ok(toResponse(flightService.fetchFlight(flightId)));
    }

    @GetMapping
    public ResponseEntity<List<FlightResponse>> listFlights(
            @RequestParam(name = "from", required = false) String originCity,
            @RequestParam(name = "to", required = false) String destinationCity,
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate scheduleDate
    ) {
        List<Flight> flights;
        if (originCity != null && destinationCity != null && scheduleDate != null) {
            flights = flightService.searchFlights(originCity, destinationCity, scheduleDate);
        } else {
            flights = flightService.listActiveFlights();
        }
        return ResponseEntity.ok(flights.stream().map(this::toResponse).toList());
    }

    private FlightResponse toResponse(Flight flight) {
        FlightResponse response = new FlightResponse();
        response.setId(flight.getId());
        response.setFlightNumber(flight.getFlightNumber());
        response.setAirlineName(flight.getAirlineName());
        response.setOriginCity(flight.getOriginCity());
        response.setDestinationCity(flight.getDestinationCity());
        response.setScheduleDate(flight.getScheduleDate());
        response.setDepartureTime(flight.getDepartureTime());
        response.setArrivalTime(flight.getArrivalTime());
        response.setBaseFare(flight.getBaseFare());
        response.setTotalSeats(flight.getTotalSeats());
        response.setAvailableSeats(flight.getAvailableSeats());
        response.setStatus(flight.getStatus());
        response.setCreatedAt(flight.getCreatedAt());
        response.setUpdatedAt(flight.getUpdatedAt());
        return response;
    }
}


