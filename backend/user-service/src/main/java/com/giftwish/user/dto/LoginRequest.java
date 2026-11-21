package com.giftwish.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for user login.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    
    @NotBlank(message = "Email is required / ईमेल आवश्यक है")
    @Email(message = "Invalid email format / अमान्य ईमेल प्रारूप")
    private String email;
    
    @NotBlank(message = "Password is required / पासवर्ड आवश्यक है")
    private String password;
    
    // Device info for security tracking
    private String deviceInfo;
}
