package com.ticketflow.customerservice.dto;

import com.ticketflow.customerservice.entities.Customer;

public record AuthResponse(
    Long id,
    String firstName,
    String lastName,
    String email,
    String phone,
    String role,
    String token
) {
    public static AuthResponse from(Customer customer, String token) {
        return new AuthResponse(
            customer.getId(),
            customer.getFirstName(),
            customer.getLastName(),
            customer.getEmail(),
            customer.getPhone(),
            customer.getRole().name(),
            token
        );
    }
}
