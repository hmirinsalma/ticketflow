package com.ticketflow.bookingservice.service;

import com.ticketflow.bookingservice.client.EventClient;
import com.ticketflow.bookingservice.dto.BookingRequest;
import com.ticketflow.bookingservice.dto.EventResponse;
import com.ticketflow.bookingservice.entities.Booking;
import com.ticketflow.bookingservice.repos.BookingRepository;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final EventClient eventClient;
    private final BookingRepository repository;

    public BookingService(EventClient eventClient, BookingRepository repository) {
        this.eventClient = eventClient;
        this.repository = repository;
    }

    @Transactional
    @CircuitBreaker(name = "eventClient", fallbackMethod = "createBookingFallback")
    public Booking create(BookingRequest request) {
        // Idempotency check
        if (request.idempotencyKey() != null && !request.idempotencyKey().isBlank()) {
            var existing = repository.findByIdempotencyKey(request.idempotencyKey().trim());
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        EventResponse event = eventClient.getById(request.eventId());
        if (event == null || !event.published()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found or not published");
        }

        if (event.availableSeats() < request.quantity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Not enough seats available. Only " + event.availableSeats() + " seats left.");
        }

        // Atomic seat hold in Event Service
        eventClient.decrementSeats(request.eventId(), request.quantity());

        try {
            Booking booking = new Booking(
                    request.customerId(),
                    request.eventId(),
                    request.quantity()
            );
            if (request.idempotencyKey() != null && !request.idempotencyKey().isBlank()) {
                booking.setIdempotencyKey(request.idempotencyKey().trim());
            }
            if (event.price() != null) {
                booking.setTotalPrice(event.price().multiply(BigDecimal.valueOf(request.quantity())));
            }
            return repository.save(booking);
        } catch (RuntimeException ex) {
            // Compensating action if saving booking fails
            safeRestoreSeats(request.eventId(), request.quantity());
            throw ex;
        }
    }

    @Transactional
    public Booking confirmBooking(Long id) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        if (booking.getStatus() == Booking.BookingStatus.CONFIRMED) {
            // Idempotent confirmation
            return booking;
        }
        if (booking.getStatus() != Booking.BookingStatus.PENDING_PAYMENT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cannot confirm booking in status: " + booking.getStatus());
        }
        booking.confirm();
        return repository.save(booking);
    }

    @Transactional
    public Booking cancelBooking(Long id) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            return booking;
        }
        if (booking.getStatus() == Booking.BookingStatus.EXPIRED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking already expired");
        }
        booking.cancel();
        Booking saved = repository.save(booking);
        safeRestoreSeats(booking.getEventId(), booking.getQuantity());
        return saved;
    }

    @Scheduled(fixedDelay = 60_000)  // Toutes les 60 secondes
    @Transactional
    public void expireStaleBookings() {
        List<Booking> expired = repository.findByStatusAndExpiresAtBefore(
                Booking.BookingStatus.PENDING_PAYMENT, Instant.now());
        
        if (expired.isEmpty()) {
            return;  // Pas de logs si rien à faire
        }
        
        log.info("⏰ Found {} expired bookings to process", expired.size());
        
        int successCount = 0;
        int failCount = 0;
        
        for (Booking booking : expired) {
            try {
                booking.expire();
                repository.save(booking);
                safeRestoreSeats(booking.getEventId(), booking.getQuantity());
                successCount++;
                log.info("✅ Expired booking #{} and restored {} seats for event #{}", 
                        booking.getId(), booking.getQuantity(), booking.getEventId());
                
                // TODO: Publier événement Kafka "BookingExpired" pour notification
                // kafkaTemplate.send("booking-expired", new BookingExpiredEvent(booking));
                
            } catch (Exception e) {
                failCount++;
                log.error("❌ Failed to expire booking #{}: {}", booking.getId(), e.getMessage(), e);
            }
        }
        
        log.info("📊 Booking expiration summary: {} success, {} failed", successCount, failCount);
    }

    private void safeRestoreSeats(Long eventId, int quantity) {
        try {
            eventClient.incrementSeats(eventId, quantity);
        } catch (Exception e) {
            log.error("Failed to restore {} seats for event #{}: {}", quantity, eventId, e.getMessage());
        }
    }

    private Booking createBookingFallback(BookingRequest request, Throwable ex) {
        if (ex instanceof ResponseStatusException rse) {
            throw rse;
        }
        if (ex instanceof FeignException.NotFound) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
        }
        if (ex instanceof FeignException.Conflict) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough seats available");
        }
        log.error("Event service unavailable during booking creation: {}", ex.getMessage());
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Event service is currently unavailable. Please try again later.");
    }
}
