package com.flightplanner.reservation.service.impl;

import com.flightplanner.reservation.dto.BookingRequest;
import com.flightplanner.reservation.dto.MealPreferenceUpdateRequest;
import com.flightplanner.reservation.entity.Booking;
import com.flightplanner.reservation.entity.Flight;
import com.flightplanner.reservation.entity.Passenger;
import com.flightplanner.reservation.entity.enums.BookingStatus;
import com.flightplanner.reservation.entity.enums.FlightStatus;
import com.flightplanner.reservation.exception.BusinessValidationException;
import com.flightplanner.reservation.exception.ResourceNotFoundException;
import com.flightplanner.reservation.repository.BookingRepository;
import com.flightplanner.reservation.service.BookingService;
import com.flightplanner.reservation.service.FlightService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class BookingServiceImpl implements BookingService {

    private final FlightService flightService;
    private final BookingRepository bookingRepository;

    public BookingServiceImpl(FlightService flightService, BookingRepository bookingRepository) {
        this.flightService = flightService;
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional
    public Booking createBooking(BookingRequest request) {
        Flight flight = flightService.fetchFlight(request.getFlightId());
        if (flight.getStatus() != FlightStatus.SCHEDULED) {
            throw new BusinessValidationException("Flight %d is not open for booking".formatted(flight.getId()));
        }
        int seatsRequested = request.getPassengers().size();
        if (flight.getAvailableSeats() < seatsRequested) {
            throw new BusinessValidationException("Only %d seats left".formatted(flight.getAvailableSeats()));
        }

        Booking booking = new Booking();
        booking.setPnr(generatePnr());
        booking.setUserName(request.getUserName());
        booking.setUserEmail(request.getUserEmail());
        booking.setMobileNumber(request.getMobileNumber());
        booking.setMealPreference(request.getMealPreference());
        booking.setNumberOfSeats(seatsRequested);
        booking.setTotalFare(flight.getBaseFare() * seatsRequested);
        booking.setJourneyDate(flight.getScheduleDate());
        booking.setFlight(flight);

        List<Passenger> passengers = request.getPassengers().stream().map(p -> {
            Passenger passenger = new Passenger();
            passenger.setFullName(p.getFullName());
            passenger.setGender(p.getGender());
            passenger.setAge(p.getAge());
            passenger.setSeatNumber(p.getSeatNumber());
            passenger.setBooking(booking);
            return passenger;
        }).toList();

        booking.setPassengers(passengers);

        flightService.adjustInventory(flight.getId(), -seatsRequested);
        return bookingRepository.save(booking);
    }

    @Override
    public Booking fetchByPnr(String pnr) {
        return bookingRepository.findByPnr(pnr)
                .orElseThrow(() -> new ResourceNotFoundException("Booking %s not found".formatted(pnr)));
    }

    @Override
    public List<Booking> findHistory(String emailId) {
        return bookingRepository.findByUserEmailIgnoreCaseOrderByBookingDateDesc(emailId);
    }

    @Override
    @Transactional
    public Booking cancelBooking(String pnr) {
        Booking booking = fetchByPnr(pnr);
        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new BusinessValidationException("Booking already cancelled");
        }
        if (!booking.getJourneyDate().isAfter(LocalDate.now())) {
            throw new BusinessValidationException("Cannot cancel on or after travel date");
        }
        booking.setBookingStatus(BookingStatus.CANCELLED);
        flightService.adjustInventory(booking.getFlight().getId(), booking.getNumberOfSeats());
        return bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public Booking updateMealPreference(String pnr, MealPreferenceUpdateRequest request) {
        Booking booking = fetchByPnr(pnr);
        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new BusinessValidationException("Cannot update meal for cancelled booking");
        }
        booking.setMealPreference(request.getMealPreference());
        return bookingRepository.save(booking);
    }

    private String generatePnr() {
        return "PNR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}


