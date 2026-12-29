
package com.example.seatreservation.controller;

import com.example.seatreservation.dto.CreateSeatRequest;
import com.example.seatreservation.entity.Seat;
import com.example.seatreservation.service.SeatService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/events/{eventId}/seats")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @PostMapping
    public Seat addSeat(
            @PathVariable Long eventId,
            @RequestBody CreateSeatRequest request) {

        return seatService.addSeat(
                eventId,
                request.getSeatNumber()
        );
    }

    @GetMapping
    public List<Seat> getSeats(@PathVariable Long eventId) {
        return seatService.getSeatsByEvent(eventId);
    }

    @GetMapping("/available")
    public List<Seat> getAvailableSeats(
            @PathVariable Long eventId) {

        return seatService.getAvailableSeats(eventId);
    }
}
