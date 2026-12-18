package com.ticketflow.bookingservice.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;
    private Long eventId;
    private int quantity;
    private BigDecimal totalPrice;
    
    @Enumerated(EnumType.STRING)
    private BookingStatus status;
    
    private Instant createdAt;

    public enum BookingStatus {
        PENDING_PAYMENT,  // En attente de paiement
        CONFIRMED,        // Confirmé (payé)
        CANCELLED         // Annulé
    }

    public Booking() {}

    public Booking(Long customerId, Long eventId, int quantity) {
        this.customerId = customerId;
        this.eventId = eventId;
        this.quantity = quantity;
        this.status = BookingStatus.PENDING_PAYMENT;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public Long getEventId() { return eventId; }
    public int getQuantity() { return quantity; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public BookingStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public void confirm() { this.status = BookingStatus.CONFIRMED; }
    public void cancel() { this.status = BookingStatus.CANCELLED; }
}
