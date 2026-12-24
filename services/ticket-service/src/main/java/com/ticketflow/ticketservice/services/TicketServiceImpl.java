package com.ticketflow.ticketservice.services;

import com.ticketflow.ticketservice.client.BookingClient;
import com.ticketflow.ticketservice.client.BookingResponse;
import com.ticketflow.ticketservice.dto.TicketRequest;
import com.ticketflow.ticketservice.entities.Ticket;
import com.ticketflow.ticketservice.entities.TicketStatus;
import com.ticketflow.ticketservice.exceptions.TicketNotFoundException;
import com.ticketflow.ticketservice.repositories.TicketRepository;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class TicketServiceImpl implements TicketService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final TicketRepository ticketRepository;
    private final BookingClient bookingClient;
    private final String publicBaseUrl;

    public TicketServiceImpl(
            TicketRepository ticketRepository,
            BookingClient bookingClient,
            @Value("${app.public-base-url:http://localhost:8080}") String publicBaseUrl) {
        this.ticketRepository = ticketRepository;
        this.bookingClient = bookingClient;
        this.publicBaseUrl = publicBaseUrl.endsWith("/")
                ? publicBaseUrl.substring(0, publicBaseUrl.length() - 1)
                : publicBaseUrl;
    }

    @Override
    public Ticket generateTicket(TicketRequest request) {
        BookingResponse booking = bookingClient.getBookingById(request.getBookingId());
        if (booking == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found");
        }
        if (!"CONFIRMED".equalsIgnoreCase(booking.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cannot issue ticket for booking in status: " + booking.getStatus());
        }

        String ticketCode = generateUniqueTicketCode();
        Ticket ticket = new Ticket(
                request.getBookingId(),
                request.getEventId(),
                request.getCustomerId(),
                ticketCode
        );
        ticket.setSeatNumber(request.getSeatNumber());
        ticket.setQrCodeUrl(publicBaseUrl + "/api/v1/tickets/download/" + ticketCode);

        return ticketRepository.save(ticket);
    }

    @Override
    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
    }

    @Override
    public Ticket getTicketByCode(String ticketCode) {
        return ticketRepository.findByTicketCode(ticketCode)
                .orElseThrow(() -> new TicketNotFoundException("ticketCode", ticketCode));
    }

    @Override
    public List<Ticket> getTicketsByBookingId(Long bookingId) {
        return ticketRepository.findByBookingId(bookingId);
    }

    @Override
    public List<Ticket> getTicketsByCustomerId(Long customerId) {
        return ticketRepository.findByCustomerId(customerId);
    }

    @Override
    public Ticket scanTicket(String ticketCode) {
        Ticket ticket = getTicketByCode(ticketCode);
        if (ticket.getStatus() != TicketStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ticket is not active. Current status: " + ticket.getStatus());
        }
        ticket.setStatus(TicketStatus.USED);
        ticket.setScannedAt(LocalDateTime.now());
        return ticketRepository.save(ticket);
    }

    @Override
    public Ticket cancelTicket(Long id) {
        Ticket ticket = getTicketById(id);
        if (ticket.getStatus() == TicketStatus.USED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot cancel a used ticket");
        }
        ticket.setStatus(TicketStatus.CANCELLED);
        return ticketRepository.save(ticket);
    }

    @Override
    public List<Ticket> getTicketsByStatus(TicketStatus status) {
        return ticketRepository.findByStatus(status);
    }

    private String generateUniqueTicketCode() {
        String code;
        do {
            byte[] randomBytes = new byte[9];
            SECURE_RANDOM.nextBytes(randomBytes);
            code = "TKT-" + Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes).toUpperCase();
        } while (ticketRepository.existsByTicketCode(code));
        return code;
    }
}
