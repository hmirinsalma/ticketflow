package com.ticketflow.eventservice.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private LocalDateTime startAt;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private int availableSeats;

    @Column(nullable = false)
    private boolean published = false;

    @Column(length = 2000)
    private String description;

    private String imageUrl;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public Event() {}

    public Event(String title, String city, String category, LocalDateTime startAt,
                 BigDecimal price, int capacity, boolean published) {
        this.title = title;
        this.city = city;
        this.category = category;
        this.startAt = startAt;
        this.price = price;
        this.capacity = capacity;
        this.availableSeats = capacity;
        this.published = published;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.availableSeats == 0) {
            this.availableSeats = this.capacity;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getCity() { return city; }
    public String getCategory() { return category; }
    public LocalDateTime getStartAt() { return startAt; }
    public BigDecimal getPrice() { return price; }
    public int getCapacity() { return capacity; }
    public int getAvailableSeats() { return availableSeats; }
    public boolean isPublished() { return published; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // Setters
    public void setTitle(String title) { this.title = title; }
    public void setCity(String city) { this.city = city; }
    public void setCategory(String category) { this.category = category; }
    public void setStartAt(LocalDateTime startAt) { this.startAt = startAt; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }
    public void setPublished(boolean published) { this.published = published; }
    public void setDescription(String description) { this.description = description; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}