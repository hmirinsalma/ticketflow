package com.ticketflow.customerservice.dto;

public record AuthResponse(
    Long id,
    String firstName,
    String lastName,
    String email,
    String phone,
    String role,
    String token
) {}
