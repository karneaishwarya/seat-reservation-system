
package com.example.seatreservation.service;

import com.example.seatreservation.entity.Event;
import com.example.seatreservation.repository.EventRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional
    public Event createEvent(
            String nameOfEvent,
            String venue,
            LocalDateTime eventDate,
            String artist,
            BigDecimal ticketPrice) {

        Event event = new Event();

        event.setNameOfEvent(nameOfEvent);
        event.setVenue(venue);
        event.setEventDate(eventDate);
        event.setArtist(artist);
        event.setTicketPrice(ticketPrice);

        return eventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Event not found with id: " + id
                        ));
    }
}
