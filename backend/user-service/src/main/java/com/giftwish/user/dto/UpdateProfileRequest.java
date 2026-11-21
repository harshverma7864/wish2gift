package com.giftwish.user.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating user profile.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {
    
    @Size(min = 2, max = 50, message = "First name must be 2-50 characters / पहला नाम 2-50 अक्षर का होना चाहिए")
    private String firstName;
    
    @Size(max = 50, message = "Last name too long / अंतिम नाम बहुत लंबा है")
    private String lastName;
    
    @Size(max = 100, message = "Display name too long / प्रदर्शन नाम बहुत लंबा है")
    private String displayName;
    
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid Indian mobile number / अमान्य भारतीय मोबाइल नंबर")
    private String phone;
    
    @Pattern(regexp = "^(en|hi)$", message = "Language must be 'en' or 'hi' / भाषा 'en' या 'hi' होनी चाहिए")
    private String preferredLanguage;
    
    private String profileImageUrl;
}
