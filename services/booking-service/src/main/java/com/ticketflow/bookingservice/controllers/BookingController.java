package com.ticketflow.bookingservice.controllers;

import com.ticketflow.bookingservice.dto.BookingRequest;
import com.ticketflow.bookingservice.entities.Booking;
import com.ticketflow.bookingservice.repos.BookingRepository;
import com.ticketflow.bookingservice.service.BookingService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final BookingService service;
    private final BookingRepository repository;

    public BookingController(BookingService service, BookingRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Booking> create(@Valid @RequestBody BookingRequest request) {
        Booking saved = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/bookings/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}/confirm")
    public ResponseEntity<Booking> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(service.confirmBooking(id));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Booking> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(service.cancelBooking(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.cancelBooking(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public List<Booking> list() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @GetMapping("/customer/{customerId}")
    public List<Booking> listByCustomer(@PathVariable Long customerId) {
        return repository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    @GetMapping("/my-bookings")
    public List<Booking> myBookings(
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestParam(value = "customerId", required = false) Long queryCustomerId) {
        Long effectiveId = headerUserId != null ? headerUserId : queryCustomerId;
        if (effectiveId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User identifier is required");
        }
        return repository.findByCustomerIdOrderByCreatedAtDesc(effectiveId);
    }

    @GetMapping("/{id}")
    public Booking get(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }
}
