package com.ticketflow.ticketservice.repositories;

import com.ticketflow.ticketservice.entities.Ticket;
import com.ticketflow.ticketservice.entities.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    // Trouver tous les tickets d'un booking
    List<Ticket> findByBookingId(Long bookingId);
    
    // Trouver tous les tickets d'un customer
    List<Ticket> findByCustomerId(Long customerId);
    
    // Trouver tous les tickets d'un événement
    List<Ticket> findByEventId(Long eventId);
    
    // Trouver un ticket par son code unique
    Optional<Ticket> findByTicketCode(String ticketCode);
    
    // Trouver les tickets par statut
    List<Ticket> findByStatus(TicketStatus status);
    
    // Trouver les tickets d'un customer avec un statut spécifique
    List<Ticket> findByCustomerIdAndStatus(Long customerId, TicketStatus status);
    
    // Vérifier si un ticket code existe déjà
    boolean existsByTicketCode(String ticketCode);
}
