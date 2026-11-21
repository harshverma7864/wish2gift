package com.giftwish.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * DTO for user profile information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {
    
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String displayName;
    private String profileImageUrl;
    private String phone;
    private boolean emailVerified;
    private boolean phoneVerified;
    private String preferredLanguage;
    private Set<String> roles;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
}
