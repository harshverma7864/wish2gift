package com.giftwish.event.controller;

import com.giftwish.common.dto.ApiResponse;
import com.giftwish.common.dto.PagedResponse;
import com.giftwish.event.dto.EventGuestRequest;
import com.giftwish.event.dto.EventGuestResponse;
import com.giftwish.event.dto.RsvpRequest;
import com.giftwish.event.entity.EventGuest.RsvpStatus;
import com.giftwish.event.service.EventGuestService;
import com.giftwish.event.service.EventGuestService.GuestStats;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Event Guest operations.
 * इवेंट अतिथि ऑपरेशन के लिए REST कंट्रोलर
 */
@RestController
@RequestMapping("/api/v1/events/{eventId}/guests")
@RequiredArgsConstructor
public class EventGuestController {
    
    private final EventGuestService guestService;
    
    /**
     * Add guest to event.
     * POST /api/v1/events/{eventId}/guests
     */
    @PostMapping
    public ResponseEntity<ApiResponse<EventGuestResponse>> addGuest(
            @PathVariable UUID eventId,
            @Valid @RequestBody EventGuestRequest request) {
        
        EventGuestResponse guest = guestService.addGuest(eventId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(guest));
    }
    
    /**
     * Add multiple guests (bulk).
     * POST /api/v1/events/{eventId}/guests/bulk
     */
    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<EventGuestResponse>>> addGuestsBulk(
            @PathVariable UUID eventId,
            @Valid @RequestBody List<EventGuestRequest> requests) {
        
        List<EventGuestResponse> guests = guestService.addGuestsBulk(eventId, requests);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(guests, 
                        guests.size() + " guests added successfully",
                        guests.size() + " अतिथि सफलतापूर्वक जोड़े गए"));
    }
    
    /**
     * Get all guests for event.
     * GET /api/v1/events/{eventId}/guests
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<EventGuestResponse>>> getGuests(
            @PathVariable UUID eventId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        PagedResponse<EventGuestResponse> guests = guestService.getGuestsByEventId(eventId, page, size);
        return ResponseEntity.ok(ApiResponse.success(guests));
    }
    
    /**
     * Search guests.
     * GET /api/v1/events/{eventId}/guests/search
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<EventGuestResponse>>> searchGuests(
            @PathVariable UUID eventId,
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        PagedResponse<EventGuestResponse> guests = guestService.searchGuests(eventId, query, page, size);
        return ResponseEntity.ok(ApiResponse.success(guests));
    }
    
    /**
     * Get guests by RSVP status.
     * GET /api/v1/events/{eventId}/guests/rsvp/{status}
     */
    @GetMapping("/rsvp/{status}")
    public ResponseEntity<ApiResponse<List<EventGuestResponse>>> getGuestsByRsvpStatus(
            @PathVariable UUID eventId,
            @PathVariable RsvpStatus status) {
        
        List<EventGuestResponse> guests = guestService.getGuestsByRsvpStatus(eventId, status);
        return ResponseEntity.ok(ApiResponse.success(guests));
    }
    
    /**
     * Get guest statistics.
     * GET /api/v1/events/{eventId}/guests/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<GuestStats>> getGuestStats(
            @PathVariable UUID eventId) {
        
        GuestStats stats = guestService.getGuestStats(eventId);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    /**
     * Get pending invitations.
     * GET /api/v1/events/{eventId}/guests/pending-invitations
     */
    @GetMapping("/pending-invitations")
    public ResponseEntity<ApiResponse<List<EventGuestResponse>>> getPendingInvitations(
            @PathVariable UUID eventId) {
        
        List<EventGuestResponse> guests = guestService.getPendingInvitations(eventId);
        return ResponseEntity.ok(ApiResponse.success(guests));
    }
    
    /**
     * Update guest.
     * PUT /api/v1/events/{eventId}/guests/{guestId}
     */
    @PutMapping("/{guestId}")
    public ResponseEntity<ApiResponse<EventGuestResponse>> updateGuest(
            @PathVariable UUID eventId,
            @PathVariable UUID guestId,
            @Valid @RequestBody EventGuestRequest request) {
        
        EventGuestResponse guest = guestService.updateGuest(guestId, request);
        return ResponseEntity.ok(ApiResponse.success(guest, 
                "Guest updated successfully",
                "अतिथि सफलतापूर्वक अपडेट किया गया"));
    }
    
    /**
     * Remove guest.
     * DELETE /api/v1/events/{eventId}/guests/{guestId}
     */
    @DeleteMapping("/{guestId}")
    public ResponseEntity<ApiResponse<Void>> removeGuest(
            @PathVariable UUID eventId,
            @PathVariable UUID guestId) {
        
        guestService.removeGuest(guestId);
        return ResponseEntity.ok(ApiResponse.success(null,
                "Guest removed successfully",
                "अतिथि सफलतापूर्वक हटाया गया"));
    }
    
    /**
     * Mark invitation as sent.
     * POST /api/v1/events/{eventId}/guests/{guestId}/mark-sent
     */
    @PostMapping("/{guestId}/mark-sent")
    public ResponseEntity<ApiResponse<Void>> markInvitationSent(
            @PathVariable UUID eventId,
            @PathVariable UUID guestId) {
        
        guestService.markInvitationSent(guestId);
        return ResponseEntity.ok(ApiResponse.success(null,
                "Invitation marked as sent",
                "निमंत्रण भेजा गया के रूप में चिह्नित"));
    }
    
    /**
     * Mark multiple invitations as sent.
     * POST /api/v1/events/{eventId}/guests/mark-sent-bulk
     */
    @PostMapping("/mark-sent-bulk")
    public ResponseEntity<ApiResponse<Void>> markInvitationsSent(
            @PathVariable UUID eventId,
            @RequestBody List<UUID> guestIds) {
        
        guestService.markInvitationsSent(guestIds);
        return ResponseEntity.ok(ApiResponse.success(null,
                guestIds.size() + " invitations marked as sent",
                guestIds.size() + " निमंत्रण भेजे गए के रूप में चिह्नित"));
    }
}
