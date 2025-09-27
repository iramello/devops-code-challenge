package com.ticketing.service;

import com.ticketing.model.Event;
import com.ticketing.model.Ticket;
import com.ticketing.repository.EventRepository;
import com.ticketing.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private EventRepository eventRepository;

    public List<Ticket> getAvailableTickets(Long eventId) {
        return ticketRepository.findAvailableByEventId(eventId);
    }

    @Transactional
    public Ticket reserveTicket(Long eventId, String customerEmail) {
        // Use a pessimistic lock to atomically claim a single AVAILABLE ticket
        Ticket ticket = ticketRepository.findFirstByEvent_IdAndStatusOrderByIdAsc(eventId, "AVAILABLE")
                .orElseThrow(() -> new RuntimeException("No tickets available"));

        // mark reserved
        ticket.setStatus("RESERVED");
        ticket.setCustomerEmail(customerEmail);
        ticket.setReservedUntil(LocalDateTime.now().plusMinutes(10));
        ticketRepository.save(ticket);

        // decrement availableTickets on the event atomically within the same
        // transaction
        Event event = eventRepository.findById(eventId).orElseThrow(() -> new RuntimeException("Event not found"));
        if (event.getAvailableTickets() == null || event.getAvailableTickets() <= 0) {
            throw new RuntimeException("No tickets available");
        }
        event.setAvailableTickets(event.getAvailableTickets() - 1);
        eventRepository.save(event);

        return ticket;
    }

    public List<Ticket> getCustomerTickets(String email) {
        return ticketRepository.findByCustomerEmail(email);
    }

    // BUG: Memory leak - this method runs every minute but accumulates data
    public void cleanupExpiredReservations() {
        List<Ticket> expiredTickets = ticketRepository.findAll();
        for (Ticket ticket : expiredTickets) {
            if ("RESERVED".equals(ticket.getStatus()) &&
                    ticket.getReservedUntil() != null &&
                    ticket.getReservedUntil().isBefore(LocalDateTime.now())) {
                ticket.setStatus("AVAILABLE");
                ticket.setCustomerEmail(null);
                ticket.setReservedUntil(null);
                ticketRepository.save(ticket);
            }
        }
    }
}
