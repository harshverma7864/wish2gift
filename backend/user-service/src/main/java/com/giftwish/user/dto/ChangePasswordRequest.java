package com.giftwish.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for changing password.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordRequest {
    
    @NotBlank(message = "Current password is required / वर्तमान पासवर्ड आवश्यक है")
    private String currentPassword;
    
    @NotBlank(message = "New password is required / नया पासवर्ड आवश्यक है")
    @Size(min = 8, max = 100, message = "Password must be 8-100 characters / पासवर्ड 8-100 अक्षर का होना चाहिए")
    @Pattern(
        regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$",
        message = "Password must contain at least one uppercase, one lowercase, one digit, and one special character / पासवर्ड में कम से कम एक बड़ा अक्षर, एक छोटा अक्षर, एक अंक और एक विशेष वर्ण होना चाहिए"
    )
    private String newPassword;
}
