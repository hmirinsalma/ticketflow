package com.ticketflow.eventservice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventRequest(
    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
    String title,

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must not exceed 100 characters")
    String city,

    @NotBlank(message = "Category is required")
    String category,

    @NotNull(message = "Start date is required")
    @Future(message = "Start date must be in the future")
    LocalDateTime startAt,

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Price must be positive")
    BigDecimal price,

    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 100000, message = "Capacity cannot exceed 100000")
    int capacity,

    Boolean published,

    String description,
    
    String imageUrl
) {
    public EventRequest {
        if (published == null) {
            published = false;
        }
    }
}
