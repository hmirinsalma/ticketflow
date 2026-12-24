package com.ticketflow.paymentservice.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "booking-service")
public interface BookingClient {

    @PutMapping("/api/v1/bookings/{id}/confirm")
    BookingSummary confirmBooking(@PathVariable("id") Long id);

    @GetMapping("/api/v1/bookings/{id}")
    BookingSummary getBookingById(@PathVariable("id") Long id);

    record BookingSummary(
        Long id, 
        Long customerId, 
        Long eventId, 
        Integer quantity, 
        java.math.BigDecimal totalPrice,  // ✅ Ajouté pour cohérence
        String status
    ) {}
}
