package com.ticketflow.ticketservice.controllers;

import com.ticketflow.ticketservice.dto.TicketRequest;
import com.ticketflow.ticketservice.dto.TicketResponse;
import com.ticketflow.ticketservice.entities.Ticket;
import com.ticketflow.ticketservice.entities.TicketStatus;
import com.ticketflow.ticketservice.services.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> generateTicket(@Valid @RequestBody TicketRequest request) {
        Ticket ticket = ticketService.generateTicket(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new TicketResponse(ticket));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getTicketById(@PathVariable Long id) {
        Ticket ticket = ticketService.getTicketById(id);
        return ResponseEntity.ok(new TicketResponse(ticket));
    }

    @GetMapping("/code/{ticketCode}")
    public ResponseEntity<TicketResponse> getTicketByCode(@PathVariable String ticketCode) {
        Ticket ticket = ticketService.getTicketByCode(ticketCode);
        return ResponseEntity.ok(new TicketResponse(ticket));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<TicketResponse>> getTicketsByBookingId(@PathVariable Long bookingId) {
        List<Ticket> tickets = ticketService.getTicketsByBookingId(bookingId);
        List<TicketResponse> response = tickets.stream()
                .map(TicketResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<TicketResponse>> getTicketsByCustomerId(@PathVariable Long customerId) {
        List<Ticket> tickets = ticketService.getTicketsByCustomerId(customerId);
        List<TicketResponse> response = tickets.stream()
                .map(TicketResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/scan/{ticketCode}")
    public ResponseEntity<TicketResponse> scanTicket(@PathVariable String ticketCode) {
        Ticket ticket = ticketService.scanTicket(ticketCode);
        return ResponseEntity.ok(new TicketResponse(ticket));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<TicketResponse> cancelTicket(@PathVariable Long id) {
        Ticket ticket = ticketService.cancelTicket(id);
        return ResponseEntity.ok(new TicketResponse(ticket));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TicketResponse>> getTicketsByStatus(@PathVariable TicketStatus status) {
        List<Ticket> tickets = ticketService.getTicketsByStatus(status);
        List<TicketResponse> response = tickets.stream()
                .map(TicketResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
}
