package com.ticketflow.eventservice.controllers;

import com.ticketflow.eventservice.entities.Event;
import com.ticketflow.eventservice.repos.EventRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/api/v1/events")
public class EventController {

    private final EventRepository repository;

    public EventController(EventRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Event> list() {
        return repository.findByPublishedTrueOrderByIdDesc();
    }

    @GetMapping("/all")
    public List<Event> listAll() {
        return repository.findAllByOrderByIdDesc();
    }

    @GetMapping("/{id}")
    public Event get(@PathVariable Long id) {
        return repository.findByIdAndPublishedTrue(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    @PostMapping
    public Event create(@RequestBody Event event) {
        event.setPublished(true);
        return repository.save(event);
    }

    @PutMapping("/{id}")
    public Event update(@PathVariable Long id, @RequestBody Event event) {
        Event existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        existing.setTitle(event.getTitle());
        existing.setDescription(event.getDescription());
        existing.setCategory(event.getCategory());
        existing.setCity(event.getCity());
        existing.setStartAt(event.getStartAt());
        existing.setPrice(event.getPrice());
        existing.setCapacity(event.getCapacity());
        existing.setImageUrl(event.getImageUrl());
        return repository.save(existing);
    }
    
    @PutMapping("/{id}/decrement-seats")
    public ResponseEntity<Void> decrementSeats(@PathVariable Long id, @RequestParam("quantity") int quantity) {
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        
        if (event.getAvailableSeats() < quantity) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not enough seats available");
        }
        
        event.setAvailableSeats(event.getAvailableSeats() - quantity);
        repository.save(event);
        
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repository.deleteById(id);
    }
}