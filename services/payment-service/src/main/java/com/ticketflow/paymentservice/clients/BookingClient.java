package com.ticketflow.paymentservice.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "booking-service", url = "http://localhost:8083")
public interface BookingClient {
    
    @PutMapping("/api/v1/bookings/{id}/confirm")
    void confirmBooking(@PathVariable("id") Long id);
}
