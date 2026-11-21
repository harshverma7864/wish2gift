package com.giftwish.event.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Event entity - Represents a wedding, engagement, or other celebration.
 * This is the main entity that hosts create to share their wishlist with guests.
 */
@Entity
@Table(name = "events", indexes = {
    @Index(name = "idx_events_host", columnList = "host_id"),
    @Index(name = "idx_events_slug", columnList = "slug", unique = true),
    @Index(name = "idx_events_status", columnList = "status"),
    @Index(name = "idx_events_date", columnList = "event_date")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Event {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    // ===== Host Information =====
    
    @Column(name = "host_id", nullable = false)
    private UUID hostId;  // Reference to user in user-service
    
    @Column(name = "co_host_id")
    private UUID coHostId;  // Partner (for weddings)
    
    // ===== Event Details =====
    
    @Column(nullable = false, length = 200)
    private String title;  // "Rahul & Priya's Wedding"
    
    @Column(name = "title_hindi", length = 200)
    private String titleHindi;  // "राहुल और प्रिया की शादी"
    
    @Column(length = 2000)
    private String description;
    
    @Column(name = "description_hindi", length = 2000)
    private String descriptionHindi;
    
    @Column(nullable = false, unique = true, length = 100)
    private String slug;  // "rahul-priya-wedding-2024" - URL friendly
    
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private EventType eventType;
    
    // ===== Date & Venue =====
    
    @Column(name = "event_date")
    private LocalDate eventDate;
    
    @Column(name = "event_end_date")
    private LocalDate eventEndDate;  // For multi-day events
    
    @Column(name = "venue_name", length = 200)
    private String venueName;
    
    @Column(name = "venue_address", length = 500)
    private String venueAddress;
    
    @Column(name = "venue_city", length = 100)
    private String venueCity;
    
    @Column(name = "venue_state", length = 100)
    private String venueState;
    
    @Column(name = "venue_pincode", length = 10)
    private String venuePincode;
    
    @Column(name = "venue_map_url", length = 500)
    private String venueMapUrl;  // Google Maps link
    
    // ===== Media =====
    
    @Column(name = "cover_image_url", length = 500)
    private String coverImageUrl;
    
    @Column(name = "couple_image_url", length = 500)
    private String coupleImageUrl;
    
    // ===== Host Names (Display) =====
    
    @Column(name = "host_name", length = 100)
    private String hostName;  // "Rahul Sharma"
    
    @Column(name = "co_host_name", length = 100)
    private String coHostName;  // "Priya Verma"
    
    // ===== Privacy & Settings =====
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EventStatus status = EventStatus.DRAFT;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EventPrivacy privacy = EventPrivacy.PRIVATE;
    
    @Column(name = "require_rsvp")
    @Builder.Default
    private boolean requireRsvp = false;
    
    @Column(name = "show_guest_count")
    @Builder.Default
    private boolean showGuestCount = true;
    
    @Column(name = "allow_anonymous_gifts")
    @Builder.Default
    private boolean allowAnonymousGifts = true;
    
    @Column(name = "thank_you_message", length = 1000)
    private String thankYouMessage;
    
    @Column(name = "thank_you_message_hindi", length = 1000)
    private String thankYouMessageHindi;
    
    // ===== Relationships =====
    
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<WishlistItem> wishlistItems = new ArrayList<>();
    
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<EventGuest> guests = new ArrayList<>();
    
    // ===== Timestamps =====
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "published_at")
    private LocalDateTime publishedAt;
    
    // ===== Enums =====
    
    public enum EventType {
        WEDDING,
        ENGAGEMENT,
        BABY_SHOWER,
        BIRTHDAY,
        ANNIVERSARY,
        HOUSEWARMING,
        RETIREMENT,
        GRADUATION,
        OTHER
    }
    
    public enum EventStatus {
        DRAFT,      // Not yet published
        PUBLISHED,  // Live and accepting gifts
        PAUSED,     // Temporarily paused
        COMPLETED,  // Event completed
        CANCELLED   // Event cancelled
    }
    
    public enum EventPrivacy {
        PUBLIC,     // Anyone with link can view
        PRIVATE,    // Only invited guests
        PASSWORD    // Requires password to view
    }
    
    // ===== Helper Methods =====
    
    public void addWishlistItem(WishlistItem item) {
        wishlistItems.add(item);
        item.setEvent(this);
    }
    
    public void removeWishlistItem(WishlistItem item) {
        wishlistItems.remove(item);
        item.setEvent(null);
    }
    
    @PrePersist
    public void prePersist() {
        if (slug == null || slug.isBlank()) {
            slug = generateSlug();
        }
    }
    
    private String generateSlug() {
        String base = title.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", "-")
                .substring(0, Math.min(50, title.length()));
        return base + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
