
package com.example.seatreservation.service;

import com.example.seatreservation.entity.Event;
import com.example.seatreservation.entity.Seat;
import com.example.seatreservation.repository.SeatRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SeatService {

    private final SeatRepository seatRepository;
    private final EventService eventService;

    public SeatService(
            SeatRepository seatRepository,
            EventService eventService) {
        this.seatRepository = seatRepository;
        this.eventService = eventService;
    }

    @Transactional
    public Seat addSeat(Long eventId, String seatNumber) {

        Event event = eventService.getEventById(eventId);

        Seat seat = new Seat();
        seat.setEvent(event);
        seat.setSeatNumber(seatNumber);
        seat.setStatus("AVAILABLE");

        return seatRepository.save(seat);
    }

    @Transactional(readOnly = true)
    public List<Seat> getSeatsByEvent(Long eventId) {

        eventService.getEventById(eventId);

        return seatRepository.findByEvent_Id(eventId);
    }

    @Transactional(readOnly = true)
    public List<Seat> getAvailableSeats(Long eventId) {

        eventService.getEventById(eventId);

        return seatRepository.findByEvent_IdAndStatus(
                eventId,
                "AVAILABLE"
        );
    }

    @Transactional(readOnly = true)
    public Seat getSeatById(Long seatId) {

        return seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Seat not found with id: " + seatId
                        ));
    }
}
