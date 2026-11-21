package com.giftwish.event.service;

import com.giftwish.common.dto.PagedResponse;
import com.giftwish.common.exception.BadRequestException;
import com.giftwish.common.exception.ResourceNotFoundException;
import com.giftwish.event.dto.EventGuestRequest;
import com.giftwish.event.dto.EventGuestResponse;
import com.giftwish.event.dto.RsvpRequest;
import com.giftwish.event.entity.Event;
import com.giftwish.event.entity.EventGuest;
import com.giftwish.event.entity.EventGuest.RsvpStatus;
import com.giftwish.event.repository.EventRepository;
import com.giftwish.event.repository.EventGuestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing event guests and RSVPs.
 * इवेंट अतिथि और RSVP प्रबंधन के लिए सेवा
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EventGuestService {
    
    private final EventGuestRepository guestRepository;
    private final EventRepository eventRepository;
    
    private static final String INVITATION_CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    
    /**
     * Add a guest to an event.
     * इवेंट में अतिथि जोड़ें
     */
    @Transactional
    public EventGuestResponse addGuest(UUID eventId, EventGuestRequest request) {
        Event event = findEventOrThrow(eventId);
        
        // Check if guest already exists
        if (guestRepository.existsByEventIdAndEmail(eventId, request.getEmail())) {
            throw new BadRequestException(
                    "Guest with this email already exists",
                    "इस ईमेल वाला अतिथि पहले से मौजूद है"
            );
        }
        
        EventGuest guest = EventGuest.builder()
                .event(event)
                .email(request.getEmail())
                .name(request.getName())
                .phone(request.getPhone())
                .relationship(request.getRelationship())
                .side(request.getSide())
                .invitationCode(generateInvitationCode())
                .invitedAt(LocalDateTime.now())
                .rsvpStatus(RsvpStatus.PENDING)
                .build();
        
        guest = guestRepository.save(guest);
        log.info("Guest added to event {}: {}", eventId, guest.getEmail());
        
        return EventGuestResponse.fromEntity(guest);
    }
    
    /**
     * Add multiple guests at once (bulk invite).
     * एक साथ कई अतिथि जोड़ें
     */
    @Transactional
    public List<EventGuestResponse> addGuestsBulk(UUID eventId, List<EventGuestRequest> requests) {
        return requests.stream()
                .filter(req -> !guestRepository.existsByEventIdAndEmail(eventId, req.getEmail()))
                .map(req -> addGuest(eventId, req))
                .toList();
    }
    
    /**
     * Get all guests for an event.
     * इवेंट के सभी अतिथि प्राप्त करें
     */
    @Transactional(readOnly = true)
    public PagedResponse<EventGuestResponse> getGuestsByEventId(UUID eventId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<EventGuest> guests = guestRepository.findByEventId(eventId, pageable);
        
        List<EventGuestResponse> content = guests.getContent().stream()
                .map(EventGuestResponse::fromEntity)
                .toList();
        
        return PagedResponse.of(content, page, size, guests.getTotalElements());
    }
    
    /**
     * Get guest by invitation code.
     * निमंत्रण कोड द्वारा अतिथि प्राप्त करें
     */
    @Transactional(readOnly = true)
    public EventGuestResponse getGuestByInvitationCode(String code) {
        EventGuest guest = guestRepository.findByInvitationCode(code)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Invalid invitation code",
                        "अमान्य निमंत्रण कोड"
                ));
        return EventGuestResponse.fromEntity(guest);
    }
    
    /**
     * Submit RSVP response.
     * RSVP प्रतिक्रिया सबमिट करें
     */
    @Transactional
    public EventGuestResponse submitRsvp(String invitationCode, RsvpRequest request) {
        EventGuest guest = guestRepository.findByInvitationCode(invitationCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Invalid invitation code",
                        "अमान्य निमंत्रण कोड"
                ));
        
        guest.setRsvpStatus(request.getRsvpStatus());
        guest.setRsvpAt(LocalDateTime.now());
        guest.setGuestCount(request.getGuestCount());
        guest.setDietaryPreferences(request.getDietaryPreferences());
        guest.setRsvpMessage(request.getRsvpMessage());
        
        guest = guestRepository.save(guest);
        log.info("RSVP submitted for guest: {} - {}", guest.getEmail(), request.getRsvpStatus());
        
        return EventGuestResponse.fromEntity(guest);
    }
    
    /**
     * Submit RSVP by email (for logged-in users).
     * ईमेल द्वारा RSVP सबमिट करें
     */
    @Transactional
    public EventGuestResponse submitRsvpByEmail(UUID eventId, String email, RsvpRequest request) {
        EventGuest guest = guestRepository.findByEventIdAndEmail(eventId, email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Guest not found",
                        "अतिथि नहीं मिला"
                ));
        
        guest.setRsvpStatus(request.getRsvpStatus());
        guest.setRsvpAt(LocalDateTime.now());
        guest.setGuestCount(request.getGuestCount());
        guest.setDietaryPreferences(request.getDietaryPreferences());
        guest.setRsvpMessage(request.getRsvpMessage());
        
        guest = guestRepository.save(guest);
        return EventGuestResponse.fromEntity(guest);
    }
    
    /**
     * Update guest details.
     * अतिथि विवरण अपडेट करें
     */
    @Transactional
    public EventGuestResponse updateGuest(UUID guestId, EventGuestRequest request) {
        EventGuest guest = findGuestOrThrow(guestId);
        
        if (request.getName() != null) guest.setName(request.getName());
        if (request.getPhone() != null) guest.setPhone(request.getPhone());
        if (request.getRelationship() != null) guest.setRelationship(request.getRelationship());
        if (request.getSide() != null) guest.setSide(request.getSide());
        
        guest = guestRepository.save(guest);
        return EventGuestResponse.fromEntity(guest);
    }
    
    /**
     * Remove guest from event.
     * इवेंट से अतिथि हटाएं
     */
    @Transactional
    public void removeGuest(UUID guestId) {
        EventGuest guest = findGuestOrThrow(guestId);
        guestRepository.delete(guest);
        log.info("Guest removed: {}", guestId);
    }
    
    /**
     * Get guests by RSVP status.
     * RSVP स्थिति द्वारा अतिथि प्राप्त करें
     */
    @Transactional(readOnly = true)
    public List<EventGuestResponse> getGuestsByRsvpStatus(UUID eventId, RsvpStatus status) {
        List<EventGuest> guests = guestRepository.findByEventIdAndRsvpStatus(eventId, status);
        return guests.stream()
                .map(EventGuestResponse::fromEntity)
                .toList();
    }
    
    /**
     * Search guests.
     * अतिथि खोजें
     */
    @Transactional(readOnly = true)
    public PagedResponse<EventGuestResponse> searchGuests(UUID eventId, String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<EventGuest> guests = guestRepository.searchGuests(eventId, query, pageable);
        
        List<EventGuestResponse> content = guests.getContent().stream()
                .map(EventGuestResponse::fromEntity)
                .toList();
        
        return PagedResponse.of(content, page, size, guests.getTotalElements());
    }
    
    /**
     * Get guests pending invitation.
     * लंबित निमंत्रण वाले अतिथि प्राप्त करें
     */
    @Transactional(readOnly = true)
    public List<EventGuestResponse> getPendingInvitations(UUID eventId) {
        List<EventGuest> guests = guestRepository.findPendingInvitations(eventId);
        return guests.stream()
                .map(EventGuestResponse::fromEntity)
                .toList();
    }
    
    /**
     * Mark invitation as sent.
     * निमंत्रण भेजा गया के रूप में चिह्नित करें
     */
    @Transactional
    public void markInvitationSent(UUID guestId) {
        EventGuest guest = findGuestOrThrow(guestId);
        guest.setInvitationSent(true);
        guestRepository.save(guest);
    }
    
    /**
     * Mark invitations as sent (bulk).
     * निमंत्रण भेजा गया के रूप में चिह्नित करें (थोक)
     */
    @Transactional
    public void markInvitationsSent(List<UUID> guestIds) {
        guestIds.forEach(this::markInvitationSent);
    }
    
    /**
     * Get guest statistics.
     * अतिथि आंकड़े प्राप्त करें
     */
    @Transactional(readOnly = true)
    public GuestStats getGuestStats(UUID eventId) {
        long total = guestRepository.countByEventId(eventId);
        long pending = guestRepository.countByEventIdAndRsvpStatus(eventId, RsvpStatus.PENDING);
        long attending = guestRepository.countByEventIdAndRsvpStatus(eventId, RsvpStatus.ATTENDING);
        long notAttending = guestRepository.countByEventIdAndRsvpStatus(eventId, RsvpStatus.NOT_ATTENDING);
        long maybe = guestRepository.countByEventIdAndRsvpStatus(eventId, RsvpStatus.MAYBE);
        int totalAttending = guestRepository.getTotalAttendingCount(eventId);
        
        return GuestStats.builder()
                .totalGuests((int) total)
                .pendingRsvp((int) pending)
                .attending((int) attending)
                .notAttending((int) notAttending)
                .maybe((int) maybe)
                .totalAttendingWithPlusOnes(totalAttending)
                .build();
    }
    
    // ===== Helper Methods =====
    
    private Event findEventOrThrow(UUID eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Event not found: " + eventId,
                        "इवेंट नहीं मिला: " + eventId
                ));
    }
    
    private EventGuest findGuestOrThrow(UUID guestId) {
        return guestRepository.findById(guestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Guest not found: " + guestId,
                        "अतिथि नहीं मिला: " + guestId
                ));
    }
    
    private String generateInvitationCode() {
        StringBuilder code = new StringBuilder(8);
        for (int i = 0; i < 8; i++) {
            code.append(INVITATION_CODE_CHARS.charAt(RANDOM.nextInt(INVITATION_CODE_CHARS.length())));
        }
        return code.toString();
    }
    
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class GuestStats {
        private int totalGuests;
        private int pendingRsvp;
        private int attending;
        private int notAttending;
        private int maybe;
        private int totalAttendingWithPlusOnes;
    }
}
