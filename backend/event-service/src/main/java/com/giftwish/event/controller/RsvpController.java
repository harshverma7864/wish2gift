package com.giftwish.event.controller;

import com.giftwish.common.dto.ApiResponse;
import com.giftwish.event.dto.EventGuestResponse;
import com.giftwish.event.dto.RsvpRequest;
import com.giftwish.event.service.EventGuestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for RSVP operations (public endpoints for guests).
 * RSVP ऑपरेशन के लिए REST कंट्रोलर (अतिथियों के लिए सार्वजनिक एंडपॉइंट)
 */
@RestController
@RequestMapping("/api/v1/rsvp")
@RequiredArgsConstructor
public class RsvpController {
    
    private final EventGuestService guestService;
    
    /**
     * Get guest info by invitation code (to show RSVP form).
     * GET /api/v1/rsvp/{code}
     */
    @GetMapping("/{code}")
    public ResponseEntity<ApiResponse<EventGuestResponse>> getGuestByInvitationCode(
            @PathVariable String code) {
        
        EventGuestResponse guest = guestService.getGuestByInvitationCode(code);
        return ResponseEntity.ok(ApiResponse.success(guest));
    }
    
    /**
     * Submit RSVP response.
     * POST /api/v1/rsvp/{code}
     */
    @PostMapping("/{code}")
    public ResponseEntity<ApiResponse<EventGuestResponse>> submitRsvp(
            @PathVariable String code,
            @Valid @RequestBody RsvpRequest request) {
        
        EventGuestResponse guest = guestService.submitRsvp(code, request);
        return ResponseEntity.ok(ApiResponse.success(guest,
                "RSVP submitted successfully. Thank you!",
                "RSVP सफलतापूर्वक सबमिट किया गया। धन्यवाद!"));
    }
    
    /**
     * Submit RSVP by email (for logged-in guests).
     * POST /api/v1/rsvp/event/{eventId}
     */
    @PostMapping("/event/{eventId}")
    public ResponseEntity<ApiResponse<EventGuestResponse>> submitRsvpByEmail(
            @PathVariable UUID eventId,
            @RequestHeader("X-User-Email") String email,
            @Valid @RequestBody RsvpRequest request) {
        
        EventGuestResponse guest = guestService.submitRsvpByEmail(eventId, email, request);
        return ResponseEntity.ok(ApiResponse.success(guest,
                "RSVP submitted successfully",
                "RSVP सफलतापूर्वक सबमिट किया गया"));
    }
}
