package com.ticketflow.bookingservice.client;

import com.ticketflow.bookingservice.dto.EventResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "event-service", url = "http://localhost:8082")
public interface EventClient {
    
    @GetMapping("/api/v1/events/{id}")
    EventResponse getById(@PathVariable("id") Long id);
    
    @PutMapping("/api/v1/events/{id}/decrement-seats")
    void decrementSeats(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);
}
