package com.giftwish.event.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * EventGuest entity - Tracks invited guests and their RSVP status.
 */
@Entity
@Table(name = "event_guests", indexes = {
    @Index(name = "idx_guest_event", columnList = "event_id"),
    @Index(name = "idx_guest_user", columnList = "user_id"),
    @Index(name = "idx_guest_email", columnList = "email"),
    @Index(name = "idx_guest_status", columnList = "rsvp_status")
}, uniqueConstraints = {
    @UniqueConstraint(columnNames = {"event_id", "email"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventGuest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    // ===== Event Reference =====
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;
    
    // ===== Guest Information =====
    
    @Column(name = "user_id")
    private UUID userId;  // If guest has registered account
    
    @Column(nullable = false)
    private String email;
    
    @Column(length = 100)
    private String name;
    
    @Column(length = 15)
    private String phone;
    
    // ===== Invitation =====
    
    @Column(name = "invitation_code", length = 20)
    private String invitationCode;  // Unique code for private events
    
    @Column(name = "invited_at")
    private LocalDateTime invitedAt;
    
    @Column(name = "invitation_sent")
    @Builder.Default
    private boolean invitationSent = false;
    
    // ===== RSVP =====
    
    @Enumerated(EnumType.STRING)
    @Column(name = "rsvp_status", length = 20)
    @Builder.Default
    private RsvpStatus rsvpStatus = RsvpStatus.PENDING;
    
    @Column(name = "rsvp_at")
    private LocalDateTime rsvpAt;
    
    @Column(name = "guest_count")
    @Builder.Default
    private int guestCount = 1;  // Number of people attending (for +1s)
    
    @Column(name = "dietary_preferences", length = 200)
    private String dietaryPreferences;
    
    @Column(name = "rsvp_message", length = 500)
    private String rsvpMessage;
    
    // ===== Relationship to Host =====
    
    @Column(length = 50)
    private String relationship;  // "Friend", "Family", "Colleague"
    
    @Column(length = 50)
    private String side;  // "Bride", "Groom", "Both"
    
    // ===== Timestamps =====
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // ===== Enums =====
    
    public enum RsvpStatus {
        PENDING,
        ATTENDING,
        NOT_ATTENDING,
        MAYBE
    }
}
