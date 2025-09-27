package com.ticketing.service;

import com.ticketing.model.Event;
import com.ticketing.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EventService {
    
    @Autowired
    private EventRepository eventRepository;
    
    public List<Event> getAllEvents() {
        // BUG: This will load ALL tickets for ALL events, causing memory issues
        return eventRepository.findAllWithTickets();
    }
    
    public Event getEventById(Long id) {
        // BUG: No error handling - will throw exception if not found
        return eventRepository.findById(id).get();
    }
    
    public List<Event> getEventsWithAvailableTickets() {
        return eventRepository.findEventsWithAvailableTickets();
    }
    
    public Event createEvent(Event event) {
        return eventRepository.save(event);
    }
}
