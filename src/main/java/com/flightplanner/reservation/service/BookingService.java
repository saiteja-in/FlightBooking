package com.flightplanner.reservation.service;

import com.flightplanner.reservation.dto.BookingRequest;
import com.flightplanner.reservation.dto.MealPreferenceUpdateRequest;
import com.flightplanner.reservation.entity.Booking;

import java.util.List;

public interface BookingService {

    Booking createBooking(BookingRequest request);

    Booking fetchByPnr(String pnr);

    List<Booking> findHistory(String emailId);

    Booking cancelBooking(String pnr);

    Booking updateMealPreference(String pnr, MealPreferenceUpdateRequest request);
}


