package com.ticketflow.ticketservice.entities;

/**
 * États possibles d'un billet
 */
public enum TicketStatus {
    ACTIVE,      // Billet valide et non utilisé
    USED,        // Billet scanné et utilisé à l'entrée
    CANCELLED,   // Billet annulé (remboursement)
    EXPIRED      // Billet expiré (événement passé)
}
