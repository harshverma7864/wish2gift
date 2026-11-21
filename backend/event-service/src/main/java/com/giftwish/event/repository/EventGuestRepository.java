package com.giftwish.event.repository;

import com.giftwish.event.entity.EventGuest;
import com.giftwish.event.entity.EventGuest.RsvpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EventGuestRepository extends JpaRepository<EventGuest, UUID> {
    
    // Find guests by event
    Page<EventGuest> findByEventId(UUID eventId, Pageable pageable);
    
    List<EventGuest> findByEventIdOrderByCreatedAtDesc(UUID eventId);
    
    // Find by invitation code
    Optional<EventGuest> findByInvitationCode(String invitationCode);
    
    // Find by email
    Optional<EventGuest> findByEventIdAndEmail(UUID eventId, String email);
    
    boolean existsByEventIdAndEmail(UUID eventId, String email);
    
    // Find by user ID (registered guests)
    Optional<EventGuest> findByEventIdAndUserId(UUID eventId, UUID userId);
    
    List<EventGuest> findByUserId(UUID userId);
    
    // Find by RSVP status
    List<EventGuest> findByEventIdAndRsvpStatus(UUID eventId, RsvpStatus rsvpStatus);
    
    // Find guests who haven't received invitation
    @Query("SELECT g FROM EventGuest g WHERE g.event.id = :eventId AND g.invitationSent = false")
    List<EventGuest> findPendingInvitations(@Param("eventId") UUID eventId);
    
    // Count by RSVP status
    long countByEventIdAndRsvpStatus(UUID eventId, RsvpStatus rsvpStatus);
    
    // Total guest count (including +1s)
    @Query("SELECT COALESCE(SUM(g.guestCount), 0) FROM EventGuest g WHERE g.event.id = :eventId AND g.rsvpStatus = 'ATTENDING'")
    int getTotalAttendingCount(@Param("eventId") UUID eventId);
    
    // Search guests
    @Query("SELECT g FROM EventGuest g WHERE g.event.id = :eventId AND " +
           "(LOWER(g.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(g.email) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<EventGuest> searchGuests(@Param("eventId") UUID eventId, @Param("query") String query, Pageable pageable);
    
    // Find by relationship/side
    List<EventGuest> findByEventIdAndSide(UUID eventId, String side);
    
    List<EventGuest> findByEventIdAndRelationship(UUID eventId, String relationship);
    
    // Total count
    long countByEventId(UUID eventId);
}
