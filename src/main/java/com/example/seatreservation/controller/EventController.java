
package com.example.seatreservation.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import com.example.seatreservation.dto.CreateEventRequest;
import com.example.seatreservation.entity.Event;
import com.example.seatreservation.service.EventService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    public Event createEvent(
            @RequestBody CreateEventRequest request) {

        return eventService.createEvent(
                request.getNameOfEvent(),
                request.getVenue(),
                request.getEventDate(),
                request.getArtist(),
                request.getTicketPrice()
        );
    }

    @GetMapping
    public List<Event> getAllEvents() {
        return eventService.getAllEvents();
    }

    @GetMapping("/{id}")
    public Event getEventById(@PathVariable Long id) {
        return eventService.getEventById(id);
    }
}
