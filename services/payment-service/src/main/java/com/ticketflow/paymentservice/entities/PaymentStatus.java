package com.ticketflow.paymentservice.entities;

/**
 * États possibles d'un paiement
 */
public enum PaymentStatus {
    PENDING,     // En attente de traitement
    COMPLETED,   // Paiement réussi et confirmé
    FAILED,      // Échec du paiement
    CANCELLED,   // Annulé par l'utilisateur
    REFUNDED     // Remboursé
}
