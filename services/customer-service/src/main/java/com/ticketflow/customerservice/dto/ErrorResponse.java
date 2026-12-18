package com.ticketflow.customerservice.dto;

public record ErrorResponse(
    String code,
    String message
) {}
