package com.ticketflow.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Event Service
                .route("event-service", r -> r
                        .path("/api/v1/events/**", "/api/events/**")
                        .uri("http://localhost:8082"))
                
                // Customer Service (Auth)
                .route("customer-service", r -> r
                        .path("/api/v1/auth/**", "/api/v1/customers/**", "/api/customers/**")
                        .uri("http://localhost:8081"))
                
                // Booking Service
                .route("booking-service", r -> r
                        .path("/api/v1/bookings/**", "/api/bookings/**")
                        .uri("http://localhost:8083"))
                
                // Payment Service
                .route("payment-service", r -> r
                        .path("/api/v1/payments/**", "/api/payments/**")
                        .uri("http://localhost:8084"))
                
                // Ticket Service
                .route("ticket-service", r -> r
                        .path("/api/v1/tickets/**", "/api/tickets/**")
                        .uri("http://localhost:8085"))
                
                .build();
    }
}
