package com.giftwish.user.controller;

import com.giftwish.common.dto.ApiResponse;
import com.giftwish.user.dto.*;
import com.giftwish.user.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller - Handles registration, login, and token operations.
 * 
 * Endpoints:
 * - POST /api/v1/auth/register - Register new user
 * - POST /api/v1/auth/login - Login and get tokens
 * - POST /api/v1/auth/refresh - Refresh access token
 * - POST /api/v1/auth/logout - Logout (revoke refresh token)
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User authentication and registration APIs")
public class AuthController {
    
    private final AuthService authService;
    
    /**
     * Register a new user.
     * 
     * @param request Registration details
     * @return JWT tokens and user info
     */
    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Create a new user account and return JWT tokens")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        
        log.info("Registration request for email: {}", request.getEmail());
        
        AuthResponse authResponse = authService.register(request);
        
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                    authResponse,
                    "Registration successful! Welcome to GiftWish.",
                    "पंजीकरण सफल! GiftWish में आपका स्वागत है।"
                ));
    }
    
    /**
     * Login with email and password.
     * 
     * @param request Login credentials
     * @return JWT tokens and user info
     */
    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticate user and return JWT tokens")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("Login request for email: {}", request.getEmail());
        
        String ipAddress = getClientIpAddress(httpRequest);
        AuthResponse authResponse = authService.login(request, ipAddress);
        
        return ResponseEntity.ok(ApiResponse.success(
            authResponse,
            "Login successful! Welcome back.",
            "लॉगिन सफल! आपका फिर से स्वागत है।"
        ));
    }
    
    /**
     * Refresh access token using refresh token.
     * 
     * @param request Refresh token
     * @return New JWT tokens
     */
    @PostMapping("/refresh")
    @Operation(summary = "Refresh token", description = "Get new access token using refresh token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {
        
        log.info("Token refresh request");
        
        AuthResponse authResponse = authService.refreshToken(request);
        
        return ResponseEntity.ok(ApiResponse.success(
            authResponse,
            "Token refreshed successfully.",
            "टोकन सफलतापूर्वक रिफ्रेश किया गया।"
        ));
    }
    
    /**
     * Logout - Revoke refresh token.
     * 
     * @param request Refresh token to revoke
     * @return Success message
     */
    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Revoke refresh token and logout user")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid @RequestBody RefreshTokenRequest request) {
        
        log.info("Logout request");
        
        authService.logout(request.getRefreshToken());
        
        return ResponseEntity.ok(ApiResponse.success(
            null,
            "Logged out successfully.",
            "सफलतापूर्वक लॉग आउट किया गया।"
        ));
    }
    
    // ===== Helper Methods =====
    
    /**
     * Get client IP address from request.
     * Handles proxies and load balancers.
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
