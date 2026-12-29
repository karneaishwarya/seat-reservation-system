package com.example.seatreservation.controller;

import com.example.seatreservation.entity.Reservation;
import com.example.seatreservation.security.AuthenticatedUser;
import com.example.seatreservation.service.ReservationService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class MyBookingsController {

    private final ReservationService reservationService;

    public MyBookingsController(
            ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/my-bookings")
    public List<Reservation> getMyBookings(
            @AuthenticationPrincipal AuthenticatedUser user) {

        return reservationService.getMyBookings(
                user.userId()
        );
    }
}