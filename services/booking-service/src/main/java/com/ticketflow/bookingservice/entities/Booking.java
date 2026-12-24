package com.ticketflow.bookingservice.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Duration;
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

    @Column(unique = true, length = 120)
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    private Instant createdAt;
    private Instant expiresAt;

    public enum BookingStatus {
        PENDING_PAYMENT,
        CONFIRMED,
        CANCELLED,
        EXPIRED
    }

    public Booking() {}

    public Booking(Long customerId, Long eventId, int quantity) {
        this.customerId = customerId;
        this.eventId = eventId;
        this.quantity = quantity;
        this.status = BookingStatus.PENDING_PAYMENT;
        this.createdAt = Instant.now();
        this.expiresAt = this.createdAt.plus(Duration.ofMinutes(15));
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public Long getEventId() { return eventId; }
    public int getQuantity() { return quantity; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public BookingStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getExpiresAt() { return expiresAt; }

    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public void confirm() { this.status = BookingStatus.CONFIRMED; }
    public void cancel() { this.status = BookingStatus.CANCELLED; }
    public void expire() { this.status = BookingStatus.EXPIRED; }
}
