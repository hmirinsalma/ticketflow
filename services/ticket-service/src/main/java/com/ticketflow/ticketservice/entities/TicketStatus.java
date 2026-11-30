package com.ticketflow.ticketservice.entities;

public enum TicketStatus {
    ACTIVE,      // Ticket valide, non utilisé
    USED,        // Ticket scanné et utilisé
    CANCELLED,   // Ticket annulé (remboursement ou autre)
    EXPIRED      // Ticket expiré (événement passé)
}
