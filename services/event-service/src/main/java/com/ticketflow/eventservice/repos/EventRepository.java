package com.ticketflow.eventservice.repos;

import com.ticketflow.eventservice.entities.Event;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByPublishedTrueOrderByIdDesc();
    List<Event> findAllByOrderByIdDesc();
    Optional<Event> findByIdAndPublishedTrue(Long id);

    @Query("""
        SELECT e FROM Event e
        WHERE e.published = true
          AND (:q IS NULL OR LOWER(e.title) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(COALESCE(e.description, '')) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(e.city) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:category IS NULL OR UPPER(e.category) = UPPER(:category))
          AND (:city IS NULL OR LOWER(e.city) LIKE LOWER(CONCAT('%', :city, '%')))
          AND (:minPrice IS NULL OR e.price >= :minPrice)
          AND (:maxPrice IS NULL OR e.price <= :maxPrice)
          AND (:startDate IS NULL OR e.startAt >= :startDate)
          AND (:endDate IS NULL OR e.startAt <= :endDate)
        """)
    Page<Event> searchPublished(
            @Param("q") String q,
            @Param("category") String category,
            @Param("city") String city,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    @Modifying
    @Query("UPDATE Event e SET e.availableSeats = e.availableSeats - :quantity WHERE e.id = :id AND e.availableSeats >= :quantity")
    int decrementSeatsAtomically(@Param("id") Long id, @Param("quantity") int quantity);

    @Modifying
    @Query("UPDATE Event e SET e.availableSeats = CASE WHEN e.availableSeats + :quantity > e.capacity THEN e.capacity ELSE e.availableSeats + :quantity END WHERE e.id = :id")
    int incrementSeatsAtomically(@Param("id") Long id, @Param("quantity") int quantity);
}
