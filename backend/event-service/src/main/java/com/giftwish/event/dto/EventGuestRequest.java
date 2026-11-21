package com.giftwish.event.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for adding/updating event guests.
 * इवेंट गेस्ट जोड़ने/अपडेट करने के लिए Request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventGuestRequest {
    
    @NotBlank(message = "Email is required / ईमेल आवश्यक है")
    @Email(message = "Invalid email format / अमान्य ईमेल प्रारूप")
    private String email;
    
    @Size(max = 100)
    private String name;
    
    @Size(max = 15)
    private String phone;
    
    // Relationship
    @Size(max = 50)
    private String relationship;  // "Friend", "Family", "Colleague"
    
    @Size(max = 50)
    private String side;  // "Bride", "Groom", "Both"
}
