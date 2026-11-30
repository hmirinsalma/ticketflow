package com.ticketflow.ticketservice.exceptions;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(String message) {
        super(message);
    }

    public TicketNotFoundException(Long id) {
        super("Ticket not found with id: " + id);
    }

    public TicketNotFoundException(String field, String value) {
        super("Ticket not found with " + field + ": " + value);
    }
}
