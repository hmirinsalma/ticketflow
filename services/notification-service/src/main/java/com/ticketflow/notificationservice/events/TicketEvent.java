package com.ticketflow.notificationservice.events;

/**
 * Événement émis lors de la génération d'un billet
 */
public class TicketEvent {
    private Long ticketId;
    private Long bookingId;
    private Long eventId;
    private String eventName;
    private Long customerId;
    private String customerEmail;
    private String ticketCode;
    private String qrCodeUrl;
    private String status;

    public TicketEvent() {
    }

    public TicketEvent(Long ticketId, Long bookingId, Long eventId, String eventName,
                      Long customerId, String customerEmail, String ticketCode,
                      String qrCodeUrl, String status) {
        this.ticketId = ticketId;
        this.bookingId = bookingId;
        this.eventId = eventId;
        this.eventName = eventName;
        this.customerId = customerId;
        this.customerEmail = customerEmail;
        this.ticketCode = ticketCode;
        this.qrCodeUrl = qrCodeUrl;
        this.status = status;
    }

    // Getters and Setters
    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }

    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getTicketCode() { return ticketCode; }
    public void setTicketCode(String ticketCode) { this.ticketCode = ticketCode; }

    public String getQrCodeUrl() { return qrCodeUrl; }
    public void setQrCodeUrl(String qrCodeUrl) { this.qrCodeUrl = qrCodeUrl; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
