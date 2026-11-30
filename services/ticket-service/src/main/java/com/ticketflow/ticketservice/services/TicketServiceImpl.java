package com.ticketflow.ticketservice.services;

import com.ticketflow.ticketservice.client.BookingClient;
import com.ticketflow.ticketservice.client.BookingResponse;
import com.ticketflow.ticketservice.dto.TicketRequest;
import com.ticketflow.ticketservice.entities.Ticket;
import com.ticketflow.ticketservice.entities.TicketStatus;
import com.ticketflow.ticketservice.exceptions.TicketNotFoundException;
import com.ticketflow.ticketservice.repositories.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final BookingClient bookingClient;

    public TicketServiceImpl(TicketRepository ticketRepository, BookingClient bookingClient) {
        this.ticketRepository = ticketRepository;
        this.bookingClient = bookingClient;
    }

    @Override
    public Ticket generateTicket(TicketRequest request) {
        // Vérifier que le booking existe
        BookingResponse booking = bookingClient.getBookingById(request.getBookingId());

        // Générer un code unique
        String ticketCode = generateUniqueTicketCode();

        // Créer le ticket
        Ticket ticket = new Ticket(
                request.getBookingId(),
                request.getEventId(),
                request.getCustomerId(),
                ticketCode
        );
        ticket.setSeatNumber(request.getSeatNumber());
        ticket.setQrCodeUrl("https://qr.ticketflow.com/" + ticketCode);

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
            throw new IllegalStateException("Ticket is not active. Current status: " + ticket.getStatus());
        }

        ticket.setStatus(TicketStatus.USED);
        ticket.setScannedAt(LocalDateTime.now());

        return ticketRepository.save(ticket);
    }

    @Override
    public Ticket cancelTicket(Long id) {
        Ticket ticket = getTicketById(id);

        if (ticket.getStatus() == TicketStatus.USED) {
            throw new IllegalStateException("Cannot cancel a used ticket");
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
            code = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (ticketRepository.existsByTicketCode(code));
        return code;
    }
}
