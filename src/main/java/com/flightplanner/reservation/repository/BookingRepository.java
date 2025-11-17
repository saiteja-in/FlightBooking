package com.flightplanner.reservation.repository;

import com.flightplanner.reservation.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, String> {

    Optional<Booking> findByPnr(String pnr);

    List<Booking> findByUserEmailIgnoreCaseOrderByBookingDateDesc(String userEmail);
}


