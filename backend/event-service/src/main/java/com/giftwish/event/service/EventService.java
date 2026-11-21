package com.giftwish.event.service;

import com.giftwish.common.dto.PagedResponse;
import com.giftwish.common.exception.ForbiddenException;
import com.giftwish.common.exception.ResourceNotFoundException;
import com.giftwish.event.dto.*;
import com.giftwish.event.entity.Event;
import com.giftwish.event.entity.Event.EventStatus;
import com.giftwish.event.repository.EventRepository;
import com.giftwish.event.repository.EventGuestRepository;
import com.giftwish.event.repository.WishlistItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing events.
 * इवेंट प्रबंधन के लिए सेवा
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EventService {
    
    private final EventRepository eventRepository;
    private final EventGuestRepository guestRepository;
    private final WishlistItemRepository wishlistRepository;
    
    /**
     * Create a new event.
     * नया इवेंट बनाएं
     */
    @Transactional
    public EventResponse createEvent(UUID hostId, EventRequest request) {
        log.info("Creating event for host: {}", hostId);
        
        Event event = Event.builder()
                .hostId(hostId)
                .coHostId(request.getCoHostId())
                .title(request.getTitle())
                .titleHindi(request.getTitleHindi())
                .description(request.getDescription())
                .descriptionHindi(request.getDescriptionHindi())
                .eventType(request.getEventType())
                .eventDate(request.getEventDate())
                .eventEndDate(request.getEventEndDate())
                .venueName(request.getVenueName())
                .venueAddress(request.getVenueAddress())
                .venueCity(request.getVenueCity())
                .venueState(request.getVenueState())
                .venuePincode(request.getVenuePincode())
                .venueMapUrl(request.getVenueMapUrl())
                .coverImageUrl(request.getCoverImageUrl())
                .coupleImageUrl(request.getCoupleImageUrl())
                .hostName(request.getHostName())
                .coHostName(request.getCoHostName())
                .privacy(request.getPrivacy())
                .requireRsvp(request.isRequireRsvp())
                .showGuestCount(request.isShowGuestCount())
                .allowAnonymousGifts(request.isAllowAnonymousGifts())
                .thankYouMessage(request.getThankYouMessage())
                .thankYouMessageHindi(request.getThankYouMessageHindi())
                .status(EventStatus.DRAFT)
                .build();
        
        event = eventRepository.save(event);
        log.info("Event created with ID: {} and slug: {}", event.getId(), event.getSlug());
        
        return EventResponse.fromEntity(event);
    }
    
    /**
     * Get event by ID.
     * ID द्वारा इवेंट प्राप्त करें
     */
    @Transactional(readOnly = true)
    public EventResponse getEventById(UUID eventId) {
        Event event = findEventOrThrow(eventId);
        EventResponse response = EventResponse.fromEntity(event);
        response.setStats(getEventStats(event));
        return response;
    }
    
    /**
     * Get event by slug (for public URLs).
     * स्लग द्वारा इवेंट प्राप्त करें (सार्वजनिक URLs के लिए)
     */
    @Transactional(readOnly = true)
    public EventResponse getEventBySlug(String slug) {
        Event event = eventRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Event not found with slug: " + slug,
                        "इवेंट नहीं मिला: " + slug
                ));
        
        EventResponse response = EventResponse.fromEntity(event);
        response.setStats(getEventStats(event));
        return response;
    }
    
    /**
     * Get events for a host.
     * होस्ट के इवेंट प्राप्त करें
     */
    @Transactional(readOnly = true)
    public PagedResponse<EventResponse> getEventsByHost(UUID hostId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Event> events = eventRepository.findByHostOrCoHost(hostId, pageable);
        
        List<EventResponse> content = events.getContent().stream()
                .map(EventResponse::fromEntity)
                .toList();
        
        return PagedResponse.of(content, page, size, events.getTotalElements());
    }
    
    /**
     * Update an event.
     * इवेंट अपडेट करें
     */
    @Transactional
    public EventResponse updateEvent(UUID eventId, UUID userId, EventRequest request) {
        Event event = findEventOrThrow(eventId);
        validateHostAccess(event, userId);
        
        // Update fields
        if (request.getTitle() != null) event.setTitle(request.getTitle());
        if (request.getTitleHindi() != null) event.setTitleHindi(request.getTitleHindi());
        if (request.getDescription() != null) event.setDescription(request.getDescription());
        if (request.getDescriptionHindi() != null) event.setDescriptionHindi(request.getDescriptionHindi());
        if (request.getEventType() != null) event.setEventType(request.getEventType());
        if (request.getEventDate() != null) event.setEventDate(request.getEventDate());
        if (request.getEventEndDate() != null) event.setEventEndDate(request.getEventEndDate());
        if (request.getVenueName() != null) event.setVenueName(request.getVenueName());
        if (request.getVenueAddress() != null) event.setVenueAddress(request.getVenueAddress());
        if (request.getVenueCity() != null) event.setVenueCity(request.getVenueCity());
        if (request.getVenueState() != null) event.setVenueState(request.getVenueState());
        if (request.getVenuePincode() != null) event.setVenuePincode(request.getVenuePincode());
        if (request.getVenueMapUrl() != null) event.setVenueMapUrl(request.getVenueMapUrl());
        if (request.getCoverImageUrl() != null) event.setCoverImageUrl(request.getCoverImageUrl());
        if (request.getCoupleImageUrl() != null) event.setCoupleImageUrl(request.getCoupleImageUrl());
        if (request.getHostName() != null) event.setHostName(request.getHostName());
        if (request.getCoHostName() != null) event.setCoHostName(request.getCoHostName());
        if (request.getCoHostId() != null) event.setCoHostId(request.getCoHostId());
        if (request.getPrivacy() != null) event.setPrivacy(request.getPrivacy());
        event.setRequireRsvp(request.isRequireRsvp());
        event.setShowGuestCount(request.isShowGuestCount());
        event.setAllowAnonymousGifts(request.isAllowAnonymousGifts());
        if (request.getThankYouMessage() != null) event.setThankYouMessage(request.getThankYouMessage());
        if (request.getThankYouMessageHindi() != null) event.setThankYouMessageHindi(request.getThankYouMessageHindi());
        
        event = eventRepository.save(event);
        log.info("Event updated: {}", eventId);
        
        return EventResponse.fromEntity(event);
    }
    
    /**
     * Publish an event.
     * इवेंट प्रकाशित करें
     */
    @Transactional
    public EventResponse publishEvent(UUID eventId, UUID userId) {
        Event event = findEventOrThrow(eventId);
        validateHostAccess(event, userId);
        
        if (event.getStatus() != EventStatus.DRAFT && event.getStatus() != EventStatus.PAUSED) {
            throw new IllegalStateException("Event can only be published from DRAFT or PAUSED status");
        }
        
        event.setStatus(EventStatus.PUBLISHED);
        event.setPublishedAt(LocalDateTime.now());
        event = eventRepository.save(event);
        
        log.info("Event published: {}", eventId);
        return EventResponse.fromEntity(event);
    }
    
    /**
     * Pause an event.
     * इवेंट रोकें
     */
    @Transactional
    public EventResponse pauseEvent(UUID eventId, UUID userId) {
        Event event = findEventOrThrow(eventId);
        validateHostAccess(event, userId);
        
        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new IllegalStateException("Only published events can be paused");
        }
        
        event.setStatus(EventStatus.PAUSED);
        event = eventRepository.save(event);
        
        log.info("Event paused: {}", eventId);
        return EventResponse.fromEntity(event);
    }
    
    /**
     * Complete an event.
     * इवेंट पूर्ण करें
     */
    @Transactional
    public EventResponse completeEvent(UUID eventId, UUID userId) {
        Event event = findEventOrThrow(eventId);
        validateHostAccess(event, userId);
        
        event.setStatus(EventStatus.COMPLETED);
        event = eventRepository.save(event);
        
        log.info("Event completed: {}", eventId);
        return EventResponse.fromEntity(event);
    }
    
    /**
     * Delete an event (soft delete - mark as cancelled).
     * इवेंट हटाएं
     */
    @Transactional
    public void deleteEvent(UUID eventId, UUID userId) {
        Event event = findEventOrThrow(eventId);
        validateHostAccess(event, userId);
        
        event.setStatus(EventStatus.CANCELLED);
        eventRepository.save(event);
        
        log.info("Event cancelled: {}", eventId);
    }
    
    /**
     * Search public events.
     * सार्वजनिक इवेंट खोजें
     */
    @Transactional(readOnly = true)
    public PagedResponse<EventResponse> searchPublicEvents(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Event> events = eventRepository.searchPublicEvents(query, pageable);
        
        List<EventResponse> content = events.getContent().stream()
                .map(EventResponse::fromEntity)
                .toList();
        
        return PagedResponse.of(content, page, size, events.getTotalElements());
    }
    
    /**
     * Get upcoming events.
     * आगामी इवेंट प्राप्त करें
     */
    @Transactional(readOnly = true)
    public PagedResponse<EventResponse> getUpcomingEvents(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Event> events = eventRepository.findUpcomingEvents(LocalDate.now(), pageable);
        
        List<EventResponse> content = events.getContent().stream()
                .map(EventResponse::fromEntity)
                .toList();
        
        return PagedResponse.of(content, page, size, events.getTotalElements());
    }
    
    // ===== Helper Methods =====
    
    private Event findEventOrThrow(UUID eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Event not found with ID: " + eventId,
                        "इवेंट नहीं मिला: " + eventId
                ));
    }
    
    private void validateHostAccess(Event event, UUID userId) {
        if (!event.getHostId().equals(userId) && 
            (event.getCoHostId() == null || !event.getCoHostId().equals(userId))) {
            throw new ForbiddenException(
                    "You don't have permission to manage this event",
                    "आपको इस इवेंट को प्रबंधित करने की अनुमति नहीं है"
            );
        }
    }
    
    private EventResponse.EventStats getEventStats(Event event) {
        UUID eventId = event.getId();
        
        int wishlistCount = (int) wishlistRepository.countByEventId(eventId);
        int guestCount = (int) guestRepository.countByEventId(eventId);
        int rsvpCount = guestRepository.getTotalAttendingCount(eventId);
        BigDecimal wishlistValue = wishlistRepository.getTotalWishlistValue(eventId);
        BigDecimal reservedValue = wishlistRepository.getReservedValue(eventId);
        
        return EventResponse.EventStats.builder()
                .wishlistItemCount(wishlistCount)
                .guestCount(guestCount)
                .rsvpAttendingCount(rsvpCount)
                .totalWishlistValue(wishlistValue != null ? wishlistValue : BigDecimal.ZERO)
                .totalReservedValue(reservedValue != null ? reservedValue : BigDecimal.ZERO)
                .build();
    }
}
