package com.ticketflow.ticketservice.dto;

import com.ticketflow.ticketservice.entities.Ticket;
import com.ticketflow.ticketservice.entities.TicketStatus;
import java.time.LocalDateTime;

public class TicketResponse {
    private Long id;
    private Long bookingId;
    private Long eventId;
    private Long customerId;
    private String ticketCode;
    private TicketStatus status;
    private LocalDateTime issuedAt;
    private LocalDateTime scannedAt;
    private String qrCodeUrl;
    private String seatNumber;

    // Constructor from Entity
    public TicketResponse(Ticket ticket) {
        this.id = ticket.getId();
        this.bookingId = ticket.getBookingId();
        this.eventId = ticket.getEventId();
        this.customerId = ticket.getCustomerId();
        this.ticketCode = ticket.getTicketCode();
        this.status = ticket.getStatus();
        this.issuedAt = ticket.getIssuedAt();
        this.scannedAt = ticket.getScannedAt();
        this.qrCodeUrl = ticket.getQrCodeUrl();
        this.seatNumber = ticket.getSeatNumber();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }

    public LocalDateTime getScannedAt() {
        return scannedAt;
    }

    public void setScannedAt(LocalDateTime scannedAt) {
        this.scannedAt = scannedAt;
    }

    public String getQrCodeUrl() {
        return qrCodeUrl;
    }

    public void setQrCodeUrl(String qrCodeUrl) {
        this.qrCodeUrl = qrCodeUrl;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }
}
