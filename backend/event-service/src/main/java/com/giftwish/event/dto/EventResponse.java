package com.giftwish.event.dto;

import com.giftwish.event.entity.Event;
import com.giftwish.event.entity.Event.EventType;
import com.giftwish.event.entity.Event.EventStatus;
import com.giftwish.event.entity.Event.EventPrivacy;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for event details.
 * इवेंट विवरण के लिए Response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {
    
    private UUID id;
    private String slug;
    
    // Host info
    private UUID hostId;
    private UUID coHostId;
    private String hostName;
    private String coHostName;
    
    // Event details
    private String title;
    private String titleHindi;
    private String description;
    private String descriptionHindi;
    private EventType eventType;
    private String eventTypeDisplay;
    private String eventTypeDisplayHindi;
    
    // Date & Venue
    private LocalDate eventDate;
    private LocalDate eventEndDate;
    private String venueName;
    private String venueAddress;
    private String venueCity;
    private String venueState;
    private String venuePincode;
    private String venueMapUrl;
    
    // Media
    private String coverImageUrl;
    private String coupleImageUrl;
    
    // Status & Privacy
    private EventStatus status;
    private EventPrivacy privacy;
    
    // Settings
    private boolean requireRsvp;
    private boolean showGuestCount;
    private boolean allowAnonymousGifts;
    
    // Messages
    private String thankYouMessage;
    private String thankYouMessageHindi;
    
    // Statistics (populated separately)
    private EventStats stats;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;
    
    // ===== Factory Method =====
    
    public static EventResponse fromEntity(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .slug(event.getSlug())
                .hostId(event.getHostId())
                .coHostId(event.getCoHostId())
                .hostName(event.getHostName())
                .coHostName(event.getCoHostName())
                .title(event.getTitle())
                .titleHindi(event.getTitleHindi())
                .description(event.getDescription())
                .descriptionHindi(event.getDescriptionHindi())
                .eventType(event.getEventType())
                .eventTypeDisplay(getEventTypeDisplay(event.getEventType()))
                .eventTypeDisplayHindi(getEventTypeDisplayHindi(event.getEventType()))
                .eventDate(event.getEventDate())
                .eventEndDate(event.getEventEndDate())
                .venueName(event.getVenueName())
                .venueAddress(event.getVenueAddress())
                .venueCity(event.getVenueCity())
                .venueState(event.getVenueState())
                .venuePincode(event.getVenuePincode())
                .venueMapUrl(event.getVenueMapUrl())
                .coverImageUrl(event.getCoverImageUrl())
                .coupleImageUrl(event.getCoupleImageUrl())
                .status(event.getStatus())
                .privacy(event.getPrivacy())
                .requireRsvp(event.isRequireRsvp())
                .showGuestCount(event.isShowGuestCount())
                .allowAnonymousGifts(event.isAllowAnonymousGifts())
                .thankYouMessage(event.getThankYouMessage())
                .thankYouMessageHindi(event.getThankYouMessageHindi())
                .createdAt(event.getCreatedAt())
                .updatedAt(event.getUpdatedAt())
                .publishedAt(event.getPublishedAt())
                .build();
    }
    
    private static String getEventTypeDisplay(EventType type) {
        return switch (type) {
            case WEDDING -> "Wedding";
            case ENGAGEMENT -> "Engagement";
            case BABY_SHOWER -> "Baby Shower";
            case BIRTHDAY -> "Birthday";
            case ANNIVERSARY -> "Anniversary";
            case HOUSEWARMING -> "Housewarming";
            case RETIREMENT -> "Retirement";
            case GRADUATION -> "Graduation";
            case OTHER -> "Other";
        };
    }
    
    private static String getEventTypeDisplayHindi(EventType type) {
        return switch (type) {
            case WEDDING -> "शादी";
            case ENGAGEMENT -> "सगाई";
            case BABY_SHOWER -> "बेबी शॉवर";
            case BIRTHDAY -> "जन्मदिन";
            case ANNIVERSARY -> "सालगिरह";
            case HOUSEWARMING -> "गृह प्रवेश";
            case RETIREMENT -> "सेवानिवृत्ति";
            case GRADUATION -> "स्नातक";
            case OTHER -> "अन्य";
        };
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EventStats {
        private int wishlistItemCount;
        private int guestCount;
        private int rsvpAttendingCount;
        private int cashFundCount;
        private BigDecimal totalWishlistValue;
        private BigDecimal totalReservedValue;
        private BigDecimal totalFundsCollected;
    }
}
