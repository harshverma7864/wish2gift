package com.giftwish.event.dto;

import com.giftwish.event.entity.Event.EventType;
import com.giftwish.event.entity.Event.EventPrivacy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for creating/updating an event.
 * इवेंट बनाने/अपडेट करने के लिए Request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventRequest {
    
    @NotBlank(message = "Title is required / शीर्षक आवश्यक है")
    @Size(max = 200, message = "Title must be less than 200 characters")
    private String title;
    
    @Size(max = 200)
    private String titleHindi;
    
    @Size(max = 2000, message = "Description must be less than 2000 characters")
    private String description;
    
    @Size(max = 2000)
    private String descriptionHindi;
    
    @NotNull(message = "Event type is required / इवेंट प्रकार आवश्यक है")
    private EventType eventType;
    
    private LocalDate eventDate;
    private LocalDate eventEndDate;
    
    // Venue
    @Size(max = 200)
    private String venueName;
    
    @Size(max = 500)
    private String venueAddress;
    
    @Size(max = 100)
    private String venueCity;
    
    @Size(max = 100)
    private String venueState;
    
    @Size(max = 10)
    private String venuePincode;
    
    @Size(max = 500)
    private String venueMapUrl;
    
    // Media
    private String coverImageUrl;
    private String coupleImageUrl;
    
    // Host names for display
    @Size(max = 100)
    private String hostName;
    
    @Size(max = 100)
    private String coHostName;
    
    private UUID coHostId;
    
    // Settings
    private EventPrivacy privacy = EventPrivacy.PRIVATE;
    private boolean requireRsvp = false;
    private boolean showGuestCount = true;
    private boolean allowAnonymousGifts = true;
    
    // Thank you message
    @Size(max = 1000)
    private String thankYouMessage;
    
    @Size(max = 1000)
    private String thankYouMessageHindi;
}
