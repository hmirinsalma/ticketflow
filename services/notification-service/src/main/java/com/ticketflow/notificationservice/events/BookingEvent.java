package com.ticketflow.notificationservice.events;

import java.math.BigDecimal;

/**
 * Événement émis lors de la création ou modification d'une réservation
 */
public class BookingEvent {
    private Long bookingId;
    private Long customerId;
    private String customerEmail;
    private Long eventId;
    private String eventName;
    private Integer quantity;
    private BigDecimal totalPrice;
    private String status;

    public BookingEvent() {
    }

    public BookingEvent(Long bookingId, Long customerId, String customerEmail, Long eventId,
                        String eventName, Integer quantity, BigDecimal totalPrice, String status) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.customerEmail = customerEmail;
        this.eventId = eventId;
        this.eventName = eventName;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    // Getters and Setters
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }

    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
