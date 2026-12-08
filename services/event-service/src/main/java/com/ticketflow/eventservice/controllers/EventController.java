package com.ticketflow.eventservice.controllers;

import com.ticketflow.eventservice.dto.EventRequest;
import com.ticketflow.eventservice.dto.EventResponse;
import com.ticketflow.eventservice.entities.Event;
import com.ticketflow.eventservice.repos.EventRepository;
import com.ticketflow.eventservice.services.EventService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/events")
@CrossOrigin(origins = "*")
public class EventController {

    private final EventRepository repository;
    private final EventService eventService;

    public EventController(EventRepository repository, EventService eventService) {
        this.repository = repository;
        this.eventService = eventService;
    }

    /**
     * Liste des événements publiés (PUBLIC)
     */
    @GetMapping
    public List<Event> list() {
        return repository.findByPublishedTrue();
    }

    /**
     * Détails d'un événement publié (PUBLIC)
     */
    @GetMapping("/{id}")
    public Event get(@PathVariable Long id) {
        return repository.findByIdAndPublishedTrue(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    /**
     * Liste de TOUS les événements (ADMIN)
     */
    @GetMapping("/admin/all")
    public ResponseEntity<List<EventResponse>> getAllEvents() {
        List<EventResponse> events = eventService.getAllEvents().stream()
                .map(EventResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(events);
    }

    /**
     * Détails d'un événement (ADMIN - inclut non publiés)
     */
    @GetMapping("/admin/{id}")
    public ResponseEntity<EventResponse> getEventById(@PathVariable Long id) {
        Event event = eventService.getEventById(id);
        return ResponseEntity.ok(EventResponse.from(event));
    }

    /**
     * Créer un nouvel événement (ADMIN)
     */
    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody EventRequest request) {
        Event event = eventService.createEvent(request);
        
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(event.getId())
                .toUri();
        
        return ResponseEntity.created(location).body(EventResponse.from(event));
    }

    /**
     * Modifier un événement (ADMIN)
     */
    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRequest request) {
        Event event = eventService.updateEvent(id, request);
        return ResponseEntity.ok(EventResponse.from(event));
    }

    /**
     * Supprimer un événement (soft delete) (ADMIN)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Supprimer définitivement un événement (ADMIN)
     */
    @DeleteMapping("/{id}/hard")
    public ResponseEntity<Void> hardDeleteEvent(@PathVariable Long id) {
        eventService.hardDeleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Publier/dépublier un événement (ADMIN)
     */
    @PatchMapping("/{id}/toggle-publish")
    public ResponseEntity<EventResponse> togglePublish(@PathVariable Long id) {
        Event event = eventService.togglePublish(id);
        return ResponseEntity.ok(EventResponse.from(event));
    }

    /**
     * Recherche d'événements
     */
    @GetMapping("/search")
    public ResponseEntity<List<Event>> searchEvents(@RequestParam String q) {
        // Simple recherche par titre pour l'instant
        List<Event> events = repository.findByPublishedTrue().stream()
                .filter(e -> e.getTitle().toLowerCase().contains(q.toLowerCase()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(events);
    }
}
