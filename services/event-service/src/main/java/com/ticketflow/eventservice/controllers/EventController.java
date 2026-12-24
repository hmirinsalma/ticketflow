package com.ticketflow.eventservice.controllers;

import com.ticketflow.eventservice.entities.Event;
import com.ticketflow.eventservice.repos.EventRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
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

    @GetMapping("/paged")
    public Page<Event> listPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "startAt") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        int safePage = Math.max(page, 0);
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String safeSort = switch (sortBy) {
            case "price", "title", "startAt", "id" -> sortBy;
            default -> "startAt";
        };
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(direction, safeSort));
        return repository.searchPublished(
                blankToNull(q),
                blankToNull(category),
                blankToNull(city),
                minPrice,
                maxPrice,
                startDate,
                endDate,
                pageable);
    }

    @GetMapping("/search")
    public List<Event> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        Pageable pageable = PageRequest.of(0, 50, Sort.by(Sort.Direction.ASC, "startAt"));
        return repository.searchPublished(
                blankToNull(q),
                blankToNull(category),
                blankToNull(city),
                minPrice,
                maxPrice,
                null,
                null,
                pageable).getContent();
    }

    @GetMapping("/all")
    public List<Event> listAll() {
        return repository.findAllByOrderByIdDesc();
    }

    @GetMapping("/admin/{id}")
    public Event getAdmin(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    @GetMapping("/{id}")
    public Event get(@PathVariable Long id) {
        return repository.findByIdAndPublishedTrue(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    @PostMapping
    public ResponseEntity<Event> create(@RequestBody Event event) {
        if (event.getCapacity() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Capacity must be at least 1");
        }
        if (event.getAvailableSeats() <= 0 || event.getAvailableSeats() > event.getCapacity()) {
            event.setAvailableSeats(event.getCapacity());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(event));
    }

    @PutMapping("/{id}")
    public Event update(@PathVariable Long id, @RequestBody Event event) {
        Event existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        int soldSeats = Math.max(0, existing.getCapacity() - existing.getAvailableSeats());
        if (event.getCapacity() < soldSeats) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Capacity cannot be lower than already sold seats (" + soldSeats + ")");
        }
        existing.setTitle(event.getTitle());
        existing.setDescription(event.getDescription());
        existing.setCategory(event.getCategory());
        existing.setCity(event.getCity());
        existing.setStartAt(event.getStartAt());
        existing.setPrice(event.getPrice());
        existing.setCapacity(event.getCapacity());
        existing.setAvailableSeats(event.getCapacity() - soldSeats);
        existing.setImageUrl(event.getImageUrl());
        existing.setPublished(event.isPublished());
        return repository.save(existing);
    }

    @PatchMapping("/{id}/publish")
    public Event setPublished(@PathVariable Long id, @RequestBody(required = false) Map<String, Boolean> body) {
        Event existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        boolean next = (body != null && body.containsKey("published"))
                ? Boolean.TRUE.equals(body.get("published"))
                : !existing.isPublished();
        existing.setPublished(next);
        return repository.save(existing);
    }

    @PutMapping("/{id}/decrement-seats")
    @Transactional
    public ResponseEntity<Void> decrementSeats(@PathVariable Long id, @RequestParam("quantity") int quantity) {
        if (quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be positive");
        }
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
        }
        int updated = repository.decrementSeatsAtomically(id, quantity);
        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough seats available");
        }
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/increment-seats")
    @Transactional
    public ResponseEntity<Void> incrementSeats(@PathVariable Long id, @RequestParam("quantity") int quantity) {
        if (quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be positive");
        }
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
        }
        repository.incrementSeatsAtomically(id, quantity);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
