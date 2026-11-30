package com.ticketflow.ticketservice.services;

import com.ticketflow.ticketservice.dto.TicketRequest;
import com.ticketflow.ticketservice.entities.Ticket;
import com.ticketflow.ticketservice.entities.TicketStatus;
import java.util.List;

public interface TicketService {
    Ticket generateTicket(TicketRequest request);
    Ticket getTicketById(Long id);
    Ticket getTicketByCode(String ticketCode);
    List<Ticket> getTicketsByBookingId(Long bookingId);
    List<Ticket> getTicketsByCustomerId(Long customerId);
    Ticket scanTicket(String ticketCode);
    Ticket cancelTicket(Long id);
    List<Ticket> getTicketsByStatus(TicketStatus status);
}
