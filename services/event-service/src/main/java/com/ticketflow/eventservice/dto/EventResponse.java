package com.ticketflow.eventservice.dto;

import com.ticketflow.eventservice.entities.Event;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventResponse(
    Long id,
    String title,
    String city,
    String category,
    LocalDateTime startAt,
    BigDecimal price,
    int capacity,
    int availableSeats,
    boolean published,
    String description,
    String imageUrl,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static EventResponse from(Event event) {
        return new EventResponse(
            event.getId(),
            event.getTitle(),
            event.getCity(),
            event.getCategory(),
            event.getStartAt(),
            event.getPrice(),
            event.getCapacity(),
            event.getAvailableSeats(),
            event.isPublished(),
            event.getDescription(),
            event.getImageUrl(),
            event.getCreatedAt(),
            event.getUpdatedAt()
        );
    }
}
