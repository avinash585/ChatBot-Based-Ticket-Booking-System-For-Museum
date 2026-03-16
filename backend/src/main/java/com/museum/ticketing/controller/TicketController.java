package com.museum.ticketing.controller;

import com.museum.ticketing.entity.Ticket;
import com.museum.ticketing.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:3002"}, allowCredentials = "true")
public class TicketController {

    @Autowired
    private TicketRepository ticketRepository;

    @GetMapping
    public ResponseEntity<List<Ticket>> getAllTickets() {
        List<Ticket> tickets = ticketRepository.findByActiveTrue();
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/available")
    public ResponseEntity<List<Ticket>> getAvailableTickets() {
        List<Ticket> tickets = ticketRepository.findAvailableTickets();
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Ticket>> getTicketsByType(@PathVariable Ticket.TicketType type) {
        List<Ticket> tickets = ticketRepository.findByTypeAndActiveTrue(type);
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/available-for-date")
    public ResponseEntity<List<Ticket>> getAvailableTicketsForDate(@RequestParam String date) {
        try {
            LocalDateTime dateTime = LocalDateTime.parse(date);
            List<Ticket> tickets = ticketRepository.findAvailableTicketsForDate(dateTime);
            return ResponseEntity.ok(tickets);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicketById(@PathVariable Long id) {
        return ticketRepository.findById(id)
            .map(ticket -> ResponseEntity.ok(ticket))
            .orElse(ResponseEntity.notFound().build());
    }
}