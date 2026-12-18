package com.ticketflow.eventservice.services;

import com.ticketflow.eventservice.dto.EventRequest;
import com.ticketflow.eventservice.entities.Event;
import com.ticketflow.eventservice.repos.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EventService {

    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    /**
     * Créer un nouvel événement
     */
    public Event createEvent(EventRequest request) {
        Event event = new Event();
        event.setTitle(request.title());
        event.setCity(request.city());
        event.setCategory(request.category());
        event.setStartAt(request.startAt());
        event.setPrice(request.price());
        event.setCapacity(request.capacity());
        event.setAvailableSeats(request.capacity());
        event.setPublished(request.published() != null ? request.published() : false);
        event.setDescription(request.description());
        event.setImageUrl(request.imageUrl());
        
        return repository.save(event);
    }

    /**
     * Mettre à jour un événement existant
     */
    public Event updateEvent(Long id, EventRequest request) {
        Event event = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));

        event.setTitle(request.title());
        event.setCity(request.city());
        event.setCategory(request.category());
        event.setStartAt(request.startAt());
        event.setPrice(request.price());
        
        // Ajuster availableSeats si capacity change
        if (request.capacity() != event.getCapacity()) {
            int diff = request.capacity() - event.getCapacity();
            event.setAvailableSeats(event.getAvailableSeats() + diff);
            event.setCapacity(request.capacity());
        }
        
        event.setPublished(request.published() != null ? request.published() : event.isPublished());
        event.setDescription(request.description());
        event.setImageUrl(request.imageUrl());

        return repository.save(event);
    }

    /**
     * Supprimer un événement (soft delete en changeant published)
     */
    public void deleteEvent(Long id) {
        Event event = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
        
        // Soft delete: mettre published à false
        event.setPublished(false);
        repository.save(event);
    }

    /**
     * Supprimer définitivement un événement
     */
    public void hardDeleteEvent(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Event not found with id: " + id);
        }
        repository.deleteById(id);
    }

    /**
     * Publier/dépublier un événement
     */
    public Event togglePublish(Long id) {
        Event event = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
        
        event.setPublished(!event.isPublished());
        return repository.save(event);
    }

    /**
     * Obtenir tous les événements (incluant non publiés)
     */
    public List<Event> getAllEvents() {
        return repository.findAll();
    }

    /**
     * Obtenir un événement par ID (incluant non publié)
     */
    public Event getEventById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
    }
}
