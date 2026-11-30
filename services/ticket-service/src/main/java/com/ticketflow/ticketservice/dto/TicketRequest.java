package com.ticketflow.ticketservice.dto;

import jakarta.validation.constraints.NotNull;

public class TicketRequest {
    @NotNull(message = "Booking ID is required")
    private Long bookingId;

    @NotNull(message = "Event ID is required")
    private Long eventId;

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    private String seatNumber;

    // Constructors
    public TicketRequest() {}

    public TicketRequest(Long bookingId, Long eventId, Long customerId, String seatNumber) {
        this.bookingId = bookingId;
        this.eventId = eventId;
        this.customerId = customerId;
        this.seatNumber = seatNumber;
    }

    // Getters and Setters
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

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }
}
