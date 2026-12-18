package com.ticketflow.bookingservice.client;

import com.ticketflow.bookingservice.dto.EventResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "event-service", url = "http://localhost:8082")
public interface EventClient {
    
    @GetMapping("/api/v1/events/{id}")
    EventResponse getById(@PathVariable("id") Long id);
}
