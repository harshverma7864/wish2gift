package com.giftwish.event.dto;

import com.giftwish.event.entity.EventGuest.RsvpStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for RSVP submission.
 * RSVP सबमिट करने के लिए Request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RsvpRequest {
    
    @NotNull(message = "RSVP status is required / RSVP स्थिति आवश्यक है")
    private RsvpStatus rsvpStatus;
    
    @Min(value = 1, message = "Guest count must be at least 1")
    @Max(value = 10, message = "Guest count cannot exceed 10")
    @Builder.Default
    private int guestCount = 1;
    
    @Size(max = 200)
    private String dietaryPreferences;
    
    @Size(max = 500)
    private String rsvpMessage;
}
