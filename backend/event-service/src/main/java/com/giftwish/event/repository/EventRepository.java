package com.giftwish.event.repository;

import com.giftwish.event.entity.Event;
import com.giftwish.event.entity.Event.EventStatus;
import com.giftwish.event.entity.Event.EventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {
    
    // Find by slug (for public URL)
    Optional<Event> findBySlug(String slug);
    
    boolean existsBySlug(String slug);
    
    // Find events by host
    Page<Event> findByHostIdOrderByCreatedAtDesc(UUID hostId, Pageable pageable);
    
    List<Event> findByHostIdAndStatus(UUID hostId, EventStatus status);
    
    // Find events by co-host
    Page<Event> findByCoHostIdOrderByCreatedAtDesc(UUID coHostId, Pageable pageable);
    
    // Find events where user is host or co-host
    @Query("SELECT e FROM Event e WHERE e.hostId = :userId OR e.coHostId = :userId ORDER BY e.createdAt DESC")
    Page<Event> findByHostOrCoHost(@Param("userId") UUID userId, Pageable pageable);
    
    // Public events for discovery
    @Query("SELECT e FROM Event e WHERE e.status = 'PUBLISHED' AND e.privacy = 'PUBLIC' ORDER BY e.eventDate ASC")
    Page<Event> findPublicEvents(Pageable pageable);
    
    // Events by type
    Page<Event> findByEventTypeAndStatus(EventType eventType, EventStatus status, Pageable pageable);
    
    // Upcoming events
    @Query("SELECT e FROM Event e WHERE e.eventDate >= :today AND e.status = 'PUBLISHED' ORDER BY e.eventDate ASC")
    Page<Event> findUpcomingEvents(@Param("today") LocalDate today, Pageable pageable);
    
    // Events by date range
    @Query("SELECT e FROM Event e WHERE e.eventDate BETWEEN :startDate AND :endDate AND e.status = 'PUBLISHED'")
    List<Event> findEventsByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    // Search events
    @Query("SELECT e FROM Event e WHERE " +
           "(LOWER(e.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(e.hostName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(e.coHostName) LIKE LOWER(CONCAT('%', :query, '%'))) " +
           "AND e.status = 'PUBLISHED' AND e.privacy = 'PUBLIC'")
    Page<Event> searchPublicEvents(@Param("query") String query, Pageable pageable);
    
    // Count statistics
    long countByHostId(UUID hostId);
    
    long countByHostIdAndStatus(UUID hostId, EventStatus status);
    
    // Events by city
    Page<Event> findByVenueCityAndStatus(String city, EventStatus status, Pageable pageable);
}
