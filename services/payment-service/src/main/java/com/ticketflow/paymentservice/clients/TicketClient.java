package com.ticketflow.paymentservice.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ticket-service")
public interface TicketClient {

    @PostMapping("/api/v1/tickets")
    void generateTicket(@RequestBody TicketIssueRequest request);

    record TicketIssueRequest(Long bookingId, Long eventId, Long customerId, String seatNumber) {}
}
