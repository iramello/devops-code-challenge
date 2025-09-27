package com.ticketing.controller;

import com.ticketing.model.Ticket;
import com.ticketing.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    
    @Autowired
    private TicketService ticketService;
    
    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<Ticket>> getAvailableTickets(@PathVariable Long eventId) {
        List<Ticket> tickets = ticketService.getAvailableTickets(eventId);
        return ResponseEntity.ok(tickets);
    }
    
    @PostMapping("/reserve")
    public ResponseEntity<Ticket> reserveTicket(@RequestParam Long eventId, 
                                                @RequestParam String customerEmail) {
        Ticket ticket = ticketService.reserveTicket(eventId, customerEmail);
        return ResponseEntity.ok(ticket);
    }
    
    @GetMapping("/customer/{email}")
    public ResponseEntity<List<Ticket>> getCustomerTickets(@PathVariable String email) {
        List<Ticket> tickets = ticketService.getCustomerTickets(email);
        return ResponseEntity.ok(tickets);
    }
}
