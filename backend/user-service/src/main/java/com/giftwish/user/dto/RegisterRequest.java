package com.giftwish.user.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for user registration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    
    @NotBlank(message = "Email is required / ईमेल आवश्यक है")
    @Email(message = "Invalid email format / अमान्य ईमेल प्रारूप")
    @Size(max = 255, message = "Email too long / ईमेल बहुत लंबा है")
    private String email;
    
    @NotBlank(message = "Password is required / पासवर्ड आवश्यक है")
    @Size(min = 8, max = 100, message = "Password must be 8-100 characters / पासवर्ड 8-100 अक्षर का होना चाहिए")
    private String password;
    
    @NotBlank(message = "First name is required / पहला नाम आवश्यक है")
    @Size(min = 2, max = 50, message = "First name must be 2-50 characters / पहला नाम 2-50 अक्षर का होना चाहिए")
    private String firstName;
    
    @Size(max = 50, message = "Last name too long / अंतिम नाम बहुत लंबा है")
    private String lastName;
    
    @Pattern(regexp = "^$|^[6-9]\\d{9}$", message = "Invalid Indian mobile number / अमान्य भारतीय मोबाइल नंबर")
    private String phone;
    
    @Pattern(regexp = "^(en|hi)$", message = "Language must be 'en' or 'hi' / भाषा 'en' या 'hi' होनी चाहिए")
    @Builder.Default
    private String preferredLanguage = "en";
}
