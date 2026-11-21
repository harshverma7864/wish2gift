package com.giftwish.user.service;

import com.giftwish.common.exception.BadRequestException;
import com.giftwish.common.exception.ResourceNotFoundException;
import com.giftwish.common.exception.UnauthorizedException;
import com.giftwish.user.dto.*;
import com.giftwish.user.entity.RefreshToken;
import com.giftwish.user.entity.User;
import com.giftwish.user.repository.RefreshTokenRepository;
import com.giftwish.user.repository.UserRepository;
import com.giftwish.user.security.JwtTokenProvider;
import com.giftwish.user.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Authentication Service - Handles user registration, login, and token management.
 * 
 * Security Features:
 * - BCrypt password hashing
 * - JWT access tokens (short-lived)
 * - Refresh tokens (long-lived, stored in DB)
 * - Token rotation on refresh
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    
    /**
     * Register a new user.
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());
        
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException(
                "Email already registered. Please login or use a different email.",
                "ईमेल पहले से पंजीकृत है। कृपया लॉगिन करें या अलग ईमेल का उपयोग करें।"
            );
        }
        
        // Check if phone already exists (if provided)
        if (request.getPhone() != null && userRepository.existsByPhone(request.getPhone())) {
            throw new BadRequestException(
                "Phone number already registered.",
                "फ़ोन नंबर पहले से पंजीकृत है।"
            );
        }
        
        // Create new user
        User user = User.builder()
                .email(request.getEmail().toLowerCase().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName() != null ? request.getLastName().trim() : null)
                .phone(request.getPhone())
                .preferredLanguage(request.getPreferredLanguage())
                .build();
        
        // Add default GUEST role
        user.addRole(User.Role.GUEST);
        
        // Save user
        user = userRepository.save(user);
        
        log.info("User registered successfully: {}", user.getId());
        
        // Generate tokens
        UserPrincipal userPrincipal = UserPrincipal.create(user);
        String accessToken = tokenProvider.generateAccessToken(userPrincipal);
        String refreshToken = createRefreshToken(user, null, null);
        
        // TODO: Send verification email via Kafka
        
        return buildAuthResponse(user, accessToken, refreshToken);
    }
    
    /**
     * Login with email and password.
     */
    @Transactional
    public AuthResponse login(LoginRequest request, String ipAddress) {
        log.info("Login attempt for email: {}", request.getEmail());
        
        try {
            // Authenticate
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getEmail().toLowerCase().trim(),
                    request.getPassword()
                )
            );
            
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            
            // Update last login time
            userRepository.updateLastLoginTime(userPrincipal.getId(), LocalDateTime.now());
            
            // Get full user entity
            User user = userRepository.findById(userPrincipal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", userPrincipal.getId()));
            
            // Generate tokens
            String accessToken = tokenProvider.generateAccessToken(userPrincipal);
            String refreshToken = createRefreshToken(user, request.getDeviceInfo(), ipAddress);
            
            log.info("User logged in successfully: {}", user.getId());
            
            return buildAuthResponse(user, accessToken, refreshToken);
            
        } catch (BadCredentialsException e) {
            log.warn("Failed login attempt for email: {}", request.getEmail());
            throw new UnauthorizedException(
                "Invalid email or password. Please try again.",
                "अमान्य ईमेल या पासवर्ड। कृपया पुनः प्रयास करें।"
            );
        }
    }
    
    /**
     * Refresh access token using refresh token.
     */
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        log.info("Refreshing token");
        
        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenAndRevokedFalse(request.getRefreshToken())
                .orElseThrow(() -> new UnauthorizedException(
                    "Invalid or expired refresh token. Please login again.",
                    "अमान्य या समाप्त रिफ्रेश टोकन। कृपया पुनः लॉगिन करें।"
                ));
        
        if (refreshToken.isExpired()) {
            refreshTokenRepository.revokeByToken(request.getRefreshToken());
            throw new UnauthorizedException(
                "Refresh token expired. Please login again.",
                "रिफ्रेश टोकन समाप्त हो गया। कृपया पुनः लॉगिन करें।"
            );
        }
        
        User user = refreshToken.getUser();
        
        // Revoke old token (token rotation for security)
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
        
        // Generate new tokens
        UserPrincipal userPrincipal = UserPrincipal.create(user);
        String newAccessToken = tokenProvider.generateAccessToken(userPrincipal);
        String newRefreshToken = createRefreshToken(user, refreshToken.getDeviceInfo(), refreshToken.getIpAddress());
        
        log.info("Token refreshed successfully for user: {}", user.getId());
        
        return buildAuthResponse(user, newAccessToken, newRefreshToken);
    }
    
    /**
     * Logout - Revoke refresh token.
     */
    @Transactional
    public void logout(String refreshToken) {
        log.info("Logging out user");
        refreshTokenRepository.revokeByToken(refreshToken);
    }
    
    /**
     * Logout from all devices - Revoke all refresh tokens.
     */
    @Transactional
    public void logoutAllDevices(User user) {
        log.info("Logging out user from all devices: {}", user.getId());
        refreshTokenRepository.revokeAllByUser(user);
    }
    
    // ===== Helper Methods =====
    
    private String createRefreshToken(User user, String deviceInfo, String ipAddress) {
        String token = tokenProvider.generateRefreshToken();
        
        RefreshToken refreshToken = RefreshToken.builder()
                .token(token)
                .user(user)
                .expiresAt(LocalDateTime.now().plus(Duration.ofMillis(tokenProvider.getRefreshTokenExpirationMs())))
                .deviceInfo(deviceInfo)
                .ipAddress(ipAddress)
                .build();
        
        refreshTokenRepository.save(refreshToken);
        
        return token;
    }
    
    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getAccessTokenExpirationInSeconds())
                .user(AuthResponse.UserDto.builder()
                        .id(user.getId().toString())
                        .email(user.getEmail())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .displayName(user.getDisplayName())
                        .profileImageUrl(user.getProfileImageUrl())
                        .phone(user.getPhone())
                        .emailVerified(user.isEmailVerified())
                        .phoneVerified(user.isPhoneVerified())
                        .preferredLanguage(user.getPreferredLanguage())
                        .roles(user.getRoles().stream()
                                .map(Enum::name)
                                .collect(Collectors.toSet()))
                        .build())
                .build();
    }
}
