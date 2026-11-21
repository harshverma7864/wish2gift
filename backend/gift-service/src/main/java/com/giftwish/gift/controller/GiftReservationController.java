package com.giftwish.gift.controller;

import com.giftwish.common.dto.ApiResponse;
import com.giftwish.common.dto.PagedResponse;
import com.giftwish.gift.dto.GiftReservationRequest;
import com.giftwish.gift.dto.GiftReservationResponse;
import com.giftwish.gift.service.GiftReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Gift Reservation operations.
 * गिफ्ट आरक्षण ऑपरेशन के लिए REST कंट्रोलर
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class GiftReservationController {
    
    private final GiftReservationService reservationService;
    
    /**
     * Reserve a wishlist item.
     * POST /api/v1/events/{eventId}/reservations
     */
    @PostMapping("/events/{eventId}/reservations")
    public ResponseEntity<ApiResponse<GiftReservationResponse>> reserveItem(
            @PathVariable UUID eventId,
            @RequestHeader(value = "X-User-Id", required = false) UUID guestId,
            @Valid @RequestBody GiftReservationRequest request) {
        
        GiftReservationResponse reservation = reservationService.reserveItem(eventId, guestId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(reservation,
                        "Item reserved successfully! Don't forget to purchase it.",
                        "आइटम सफलतापूर्वक आरक्षित! इसे खरीदना न भूलें।"));
    }
    
    /**
     * Get reservation by ID.
     * GET /api/v1/reservations/{reservationId}
     */
    @GetMapping("/reservations/{reservationId}")
    public ResponseEntity<ApiResponse<GiftReservationResponse>> getReservationById(
            @PathVariable UUID reservationId) {
        
        GiftReservationResponse reservation = reservationService.getReservationById(reservationId);
        return ResponseEntity.ok(ApiResponse.success(reservation));
    }
    
    /**
     * Get reservations for an event.
     * GET /api/v1/events/{eventId}/reservations
     */
    @GetMapping("/events/{eventId}/reservations")
    public ResponseEntity<ApiResponse<PagedResponse<GiftReservationResponse>>> getEventReservations(
            @PathVariable UUID eventId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        PagedResponse<GiftReservationResponse> reservations = 
                reservationService.getReservationsByEventId(eventId, page, size);
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }
    
    /**
     * Get reservations for a wishlist item.
     * GET /api/v1/items/{itemId}/reservations
     */
    @GetMapping("/items/{itemId}/reservations")
    public ResponseEntity<ApiResponse<List<GiftReservationResponse>>> getItemReservations(
            @PathVariable UUID itemId) {
        
        List<GiftReservationResponse> reservations = reservationService.getReservationsByItemId(itemId);
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }
    
    /**
     * Get my reservations (guest's reservations).
     * GET /api/v1/reservations/my
     */
    @GetMapping("/reservations/my")
    public ResponseEntity<ApiResponse<PagedResponse<GiftReservationResponse>>> getMyReservations(
            @RequestHeader("X-User-Email") String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        PagedResponse<GiftReservationResponse> reservations = 
                reservationService.getReservationsByGuestEmail(email, page, size);
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }
    
    /**
     * Mark reservation as purchased.
     * POST /api/v1/reservations/{reservationId}/purchased
     */
    @PostMapping("/reservations/{reservationId}/purchased")
    public ResponseEntity<ApiResponse<GiftReservationResponse>> markAsPurchased(
            @PathVariable UUID reservationId) {
        
        GiftReservationResponse reservation = reservationService.markAsPurchased(reservationId);
        return ResponseEntity.ok(ApiResponse.success(reservation,
                "Item marked as purchased. Thank you for your gift!",
                "आइटम खरीदा गया के रूप में चिह्नित। आपके उपहार के लिए धन्यवाद!"));
    }
    
    /**
     * Mark reservation as delivered.
     * POST /api/v1/reservations/{reservationId}/delivered
     */
    @PostMapping("/reservations/{reservationId}/delivered")
    public ResponseEntity<ApiResponse<GiftReservationResponse>> markAsDelivered(
            @PathVariable UUID reservationId,
            @RequestParam(required = false) String trackingNumber) {
        
        GiftReservationResponse reservation = reservationService.markAsDelivered(reservationId, trackingNumber);
        return ResponseEntity.ok(ApiResponse.success(reservation,
                "Item marked as delivered",
                "आइटम डिलीवर किया गया के रूप में चिह्नित"));
    }
    
    /**
     * Cancel a reservation.
     * DELETE /api/v1/reservations/{reservationId}
     */
    @DeleteMapping("/reservations/{reservationId}")
    public ResponseEntity<ApiResponse<Void>> cancelReservation(
            @PathVariable UUID reservationId) {
        
        reservationService.cancelReservation(reservationId);
        return ResponseEntity.ok(ApiResponse.success(null,
                "Reservation cancelled",
                "आरक्षण रद्द किया गया"));
    }
    
    /**
     * Get total group contributions for an item.
     * GET /api/v1/items/{itemId}/contributions/total
     */
    @GetMapping("/items/{itemId}/contributions/total")
    public ResponseEntity<ApiResponse<GroupContributionStats>> getGroupContributions(
            @PathVariable UUID itemId) {
        
        BigDecimal total = reservationService.getTotalGroupContributions(itemId);
        int reservedQty = reservationService.getTotalReservedQuantity(itemId);
        
        GroupContributionStats stats = GroupContributionStats.builder()
                .totalGroupContributions(total)
                .totalGroupContributionsFormatted("₹" + String.format("%,.2f", total))
                .totalReservedQuantity(reservedQty)
                .build();
        
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class GroupContributionStats {
        private BigDecimal totalGroupContributions;
        private String totalGroupContributionsFormatted;
        private int totalReservedQuantity;
    }
}
