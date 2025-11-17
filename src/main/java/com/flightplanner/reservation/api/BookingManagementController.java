package com.flightplanner.reservation.api;

import com.flightplanner.reservation.dto.BookingRequest;
import com.flightplanner.reservation.dto.BookingResponse;
import com.flightplanner.reservation.dto.MealPreferenceUpdateRequest;
import com.flightplanner.reservation.dto.PassengerResponse;
import com.flightplanner.reservation.entity.Booking;
import com.flightplanner.reservation.entity.Passenger;
import com.flightplanner.reservation.exception.BusinessValidationException;
import com.flightplanner.reservation.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingManagementController {

    private final BookingService bookingService;

    public BookingManagementController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request) {
        Booking booking = bookingService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(booking));
    }

    @GetMapping("/{pnr}")
    public ResponseEntity<BookingResponse> fetchBooking(@PathVariable String pnr) {
        return ResponseEntity.ok(toResponse(bookingService.fetchByPnr(pnr)));
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> bookingHistory(@RequestParam(name = "email", required = false) String email) {
        if (email == null || email.isBlank()) {
            throw new BusinessValidationException("Email query parameter is mandatory");
        }
        List<Booking> history = bookingService.findHistory(email);
        return ResponseEntity.ok(history.stream().map(this::toResponse).toList());
    }

    @DeleteMapping("/{pnr}")
    public ResponseEntity<BookingResponse> cancelBooking(@PathVariable String pnr) {
        return ResponseEntity.ok(toResponse(bookingService.cancelBooking(pnr)));
    }

    @PatchMapping("/{pnr}/meal")
    public ResponseEntity<BookingResponse> updateMealPreference(@PathVariable String pnr, @Valid @RequestBody MealPreferenceUpdateRequest request) {
        return ResponseEntity.ok(toResponse(bookingService.updateMealPreference(pnr, request)));
    }

    private BookingResponse toResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setPnr(booking.getPnr());
        response.setUserName(booking.getUserName());
        response.setUserEmail(booking.getUserEmail());
        response.setMobileNumber(booking.getMobileNumber());
        response.setBookingDate(booking.getBookingDate());
        response.setJourneyDate(booking.getJourneyDate());
        response.setNumberOfSeats(booking.getNumberOfSeats());
        response.setMealPreference(booking.getMealPreference());
        response.setTotalFare(booking.getTotalFare());
        response.setBookingStatus(booking.getBookingStatus());
        response.setFlightId(booking.getFlight().getId());
        response.setFlightNumber(booking.getFlight().getFlightNumber());
        List<PassengerResponse> passengers = booking.getPassengers()
                .stream()
                .map(this::toPassengerResponse)
                .toList();
        response.setPassengers(passengers);
        return response;
    }

    private PassengerResponse toPassengerResponse(Passenger passenger) {
        PassengerResponse response = new PassengerResponse();
        response.setId(passenger.getId());
        response.setFullName(passenger.getFullName());
        response.setGender(passenger.getGender());
        response.setAge(passenger.getAge());
        response.setSeatNumber(passenger.getSeatNumber());
        return response;
    }
}


