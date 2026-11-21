package com.giftwish.event.controller;

import com.giftwish.common.dto.ApiResponse;
import com.giftwish.common.dto.PagedResponse;
import com.giftwish.event.dto.EventRequest;
import com.giftwish.event.dto.EventResponse;
import com.giftwish.event.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for Event operations.
 * इवेंट ऑपरेशन के लिए REST कंट्रोलर
 */
@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {
    
    private final EventService eventService;
    
    /**
     * Create a new event.
     * POST /api/v1/events
     */
    @PostMapping
    public ResponseEntity<ApiResponse<EventResponse>> createEvent(
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody EventRequest request) {
        
        EventResponse event = eventService.createEvent(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(event));
    }
    
    /**
     * Get event by ID.
     * GET /api/v1/events/{eventId}
     */
    @GetMapping("/{eventId}")
    public ResponseEntity<ApiResponse<EventResponse>> getEventById(
            @PathVariable UUID eventId) {
        
        EventResponse event = eventService.getEventById(eventId);
        return ResponseEntity.ok(ApiResponse.success(event));
    }
    
    /**
     * Get event by slug (public URL).
     * GET /api/v1/events/slug/{slug}
     */
    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<EventResponse>> getEventBySlug(
            @PathVariable String slug) {
        
        EventResponse event = eventService.getEventBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(event));
    }
    
    /**
     * Get my events (host's events).
     * GET /api/v1/events/my
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<PagedResponse<EventResponse>>> getMyEvents(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        PagedResponse<EventResponse> events = eventService.getEventsByHost(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(events));
    }
    
    /**
     * Update event.
     * PUT /api/v1/events/{eventId}
     */
    @PutMapping("/{eventId}")
    public ResponseEntity<ApiResponse<EventResponse>> updateEvent(
            @PathVariable UUID eventId,
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody EventRequest request) {
        
        EventResponse event = eventService.updateEvent(eventId, userId, request);
        return ResponseEntity.ok(ApiResponse.success(event, 
                "Event updated successfully", 
                "इवेंट सफलतापूर्वक अपडेट किया गया"));
    }
    
    /**
     * Publish event.
     * POST /api/v1/events/{eventId}/publish
     */
    @PostMapping("/{eventId}/publish")
    public ResponseEntity<ApiResponse<EventResponse>> publishEvent(
            @PathVariable UUID eventId,
            @RequestHeader("X-User-Id") UUID userId) {
        
        EventResponse event = eventService.publishEvent(eventId, userId);
        return ResponseEntity.ok(ApiResponse.success(event, 
                "Event published successfully", 
                "इवेंट सफलतापूर्वक प्रकाशित किया गया"));
    }
    
    /**
     * Pause event.
     * POST /api/v1/events/{eventId}/pause
     */
    @PostMapping("/{eventId}/pause")
    public ResponseEntity<ApiResponse<EventResponse>> pauseEvent(
            @PathVariable UUID eventId,
            @RequestHeader("X-User-Id") UUID userId) {
        
        EventResponse event = eventService.pauseEvent(eventId, userId);
        return ResponseEntity.ok(ApiResponse.success(event, 
                "Event paused", 
                "इवेंट रोका गया"));
    }
    
    /**
     * Complete event.
     * POST /api/v1/events/{eventId}/complete
     */
    @PostMapping("/{eventId}/complete")
    public ResponseEntity<ApiResponse<EventResponse>> completeEvent(
            @PathVariable UUID eventId,
            @RequestHeader("X-User-Id") UUID userId) {
        
        EventResponse event = eventService.completeEvent(eventId, userId);
        return ResponseEntity.ok(ApiResponse.success(event, 
                "Event marked as completed", 
                "इवेंट पूर्ण के रूप में चिह्नित"));
    }
    
    /**
     * Delete event.
     * DELETE /api/v1/events/{eventId}
     */
    @DeleteMapping("/{eventId}")
    public ResponseEntity<ApiResponse<Void>> deleteEvent(
            @PathVariable UUID eventId,
            @RequestHeader("X-User-Id") UUID userId) {
        
        eventService.deleteEvent(eventId, userId);
        return ResponseEntity.ok(ApiResponse.success(null, 
                "Event deleted successfully", 
                "इवेंट सफलतापूर्वक हटाया गया"));
    }
    
    /**
     * Search public events.
     * GET /api/v1/events/search
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<EventResponse>>> searchEvents(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        PagedResponse<EventResponse> events = eventService.searchPublicEvents(query, page, size);
        return ResponseEntity.ok(ApiResponse.success(events));
    }
    
    /**
     * Get upcoming public events.
     * GET /api/v1/events/upcoming
     */
    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<PagedResponse<EventResponse>>> getUpcomingEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        PagedResponse<EventResponse> events = eventService.getUpcomingEvents(page, size);
        return ResponseEntity.ok(ApiResponse.success(events));
    }
}
