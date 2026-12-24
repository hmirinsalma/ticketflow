package com.ticketflow.paymentservice.entities;

/**
 * Méthodes de paiement supportées par TicketFlow
 */
public enum PaymentMethod {
    CARD,           // Carte bancaire
    CREDIT_CARD,    // Carte bancaire (ancien nom, compatibilité)
    PAYPAL,         // PayPal
    BANK_TRANSFER,  // Virement bancaire
    MOBILE_MONEY,   // Mobile money (Orange Money, etc.)
    CASH            // Espèces (pour guichets physiques)
}
