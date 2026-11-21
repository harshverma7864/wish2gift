package com.giftwish.event.dto;

import com.giftwish.event.entity.EventGuest;
import com.giftwish.event.entity.EventGuest.RsvpStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for event guest details.
 * इवेंट गेस्ट विवरण के लिए Response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventGuestResponse {
    
    private UUID id;
    private UUID eventId;
    private UUID userId;
    
    // Guest info
    private String email;
    private String name;
    private String phone;
    
    // Invitation
    private String invitationCode;
    private LocalDateTime invitedAt;
    private boolean invitationSent;
    
    // RSVP
    private RsvpStatus rsvpStatus;
    private String rsvpStatusDisplay;
    private String rsvpStatusDisplayHindi;
    private LocalDateTime rsvpAt;
    private int guestCount;
    private String dietaryPreferences;
    private String rsvpMessage;
    
    // Relationship
    private String relationship;
    private String side;
    
    // Timestamps
    private LocalDateTime createdAt;
    
    // ===== Factory Method =====
    
    public static EventGuestResponse fromEntity(EventGuest guest) {
        return EventGuestResponse.builder()
                .id(guest.getId())
                .eventId(guest.getEvent().getId())
                .userId(guest.getUserId())
                .email(guest.getEmail())
                .name(guest.getName())
                .phone(guest.getPhone())
                .invitationCode(guest.getInvitationCode())
                .invitedAt(guest.getInvitedAt())
                .invitationSent(guest.isInvitationSent())
                .rsvpStatus(guest.getRsvpStatus())
                .rsvpStatusDisplay(getRsvpStatusDisplay(guest.getRsvpStatus()))
                .rsvpStatusDisplayHindi(getRsvpStatusDisplayHindi(guest.getRsvpStatus()))
                .rsvpAt(guest.getRsvpAt())
                .guestCount(guest.getGuestCount())
                .dietaryPreferences(guest.getDietaryPreferences())
                .rsvpMessage(guest.getRsvpMessage())
                .relationship(guest.getRelationship())
                .side(guest.getSide())
                .createdAt(guest.getCreatedAt())
                .build();
    }
    
    private static String getRsvpStatusDisplay(RsvpStatus status) {
        return switch (status) {
            case PENDING -> "Pending";
            case ATTENDING -> "Attending";
            case NOT_ATTENDING -> "Not Attending";
            case MAYBE -> "Maybe";
        };
    }
    
    private static String getRsvpStatusDisplayHindi(RsvpStatus status) {
        return switch (status) {
            case PENDING -> "लंबित";
            case ATTENDING -> "उपस्थित होंगे";
            case NOT_ATTENDING -> "उपस्थित नहीं होंगे";
            case MAYBE -> "शायद";
        };
    }
}
