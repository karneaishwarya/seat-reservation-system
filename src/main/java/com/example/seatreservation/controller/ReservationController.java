
package com.example.seatreservation.controller;

import com.example.seatreservation.dto.BulkReserveSeatRequest;
import com.example.seatreservation.dto.ReserveSeatRequest;
import com.example.seatreservation.entity.Reservation;
import com.example.seatreservation.security.AuthenticatedUser;
import com.example.seatreservation.service.ReservationService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events/{eventId}/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<Reservation> reserveSeat(
            @PathVariable Long eventId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody ReserveSeatRequest request,
            Authentication authentication) {

        AuthenticatedUser user =
                (AuthenticatedUser) authentication.getPrincipal();

        Long userId = user.userId();

        Reservation reservation = reservationService.reserveSeat(
                eventId,
                userId,
                request.getSeatId(),
                idempotencyKey
        );

        return ResponseEntity.ok(reservation);
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<Reservation>> reserveMultipleSeats(
            @PathVariable Long eventId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody BulkReserveSeatRequest request,
            Authentication authentication) {

        AuthenticatedUser user =
                (AuthenticatedUser) authentication.getPrincipal();

        Long userId = user.userId();

        List<Reservation> reservations =
                reservationService.reserveMultipleSeats(
                        eventId,
                        userId,
                        request.getSeatIds(),
                        idempotencyKey
                );

        return ResponseEntity.ok(reservations);
    }
}
