package com.giftwish.gift.service;

import com.giftwish.common.dto.PagedResponse;
import com.giftwish.common.exception.BadRequestException;
import com.giftwish.common.exception.ResourceNotFoundException;
import com.giftwish.gift.dto.GiftReservationRequest;
import com.giftwish.gift.dto.GiftReservationResponse;
import com.giftwish.gift.entity.GiftReservation;
import com.giftwish.gift.entity.GiftReservation.ReservationType;
import com.giftwish.gift.entity.GiftReservation.ReservationStatus;
import com.giftwish.gift.entity.GiftReservation.PaymentStatus;
import com.giftwish.gift.repository.GiftReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing gift reservations (wishlist items).
 * गिफ्ट आरक्षण प्रबंधन के लिए सेवा
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GiftReservationService {
    
    private final GiftReservationRepository reservationRepository;
    private final FeeCalculatorService feeCalculator;
    
    // Reservation expiry time (48 hours)
    private static final int RESERVATION_EXPIRY_HOURS = 48;
    
    /**
     * Reserve a wishlist item.
     * विशलिस्ट आइटम आरक्षित करें
     */
    @Transactional
    public GiftReservationResponse reserveItem(UUID eventId, UUID guestId, GiftReservationRequest request) {
        log.info("Reserving item {} for guest {}", request.getWishlistItemId(), request.getGuestEmail());
        
        // Check if guest already has active reservation for this item
        List<ReservationStatus> activeStatuses = List.of(ReservationStatus.RESERVED, ReservationStatus.PURCHASED);
        if (reservationRepository.existsByWishlistItemIdAndGuestEmailAndStatusIn(
                request.getWishlistItemId(), request.getGuestEmail(), activeStatuses)) {
            throw new BadRequestException(
                    "You have already reserved this item",
                    "आपने पहले ही इस आइटम को आरक्षित कर लिया है"
            );
        }
        
        GiftReservation reservation = GiftReservation.builder()
                .wishlistItemId(request.getWishlistItemId())
                .eventId(eventId)
                .guestId(guestId)
                .guestName(request.getGuestName())
                .guestEmail(request.getGuestEmail())
                .guestPhone(request.getGuestPhone())
                .reservationType(request.getReservationType())
                .quantity(request.getQuantity())
                .contributionAmount(request.getContributionAmount())
                .message(request.getMessage())
                .isAnonymous(request.isAnonymous())
                .status(ReservationStatus.RESERVED)
                .expiresAt(LocalDateTime.now().plusHours(RESERVATION_EXPIRY_HOURS))
                .build();
        
        // For group gifting, set payment as pending
        if (request.getReservationType() == ReservationType.GROUP_GIFTING) {
            reservation.setPaymentStatus(PaymentStatus.PENDING);
        }
        
        reservation = reservationRepository.save(reservation);
        log.info("Reservation created: {} for item: {}", reservation.getId(), request.getWishlistItemId());
        
        // TODO: Call event-service to update wishlist item status
        // TODO: Publish Kafka event
        
        return GiftReservationResponse.fromEntity(reservation);
    }
    
    /**
     * Get reservation by ID.
     * ID द्वारा आरक्षण प्राप्त करें
     */
    @Transactional(readOnly = true)
    public GiftReservationResponse getReservationById(UUID reservationId) {
        GiftReservation reservation = findReservationOrThrow(reservationId);
        return GiftReservationResponse.fromEntity(reservation);
    }
    
    /**
     * Get reservations for an item.
     * आइटम के आरक्षण प्राप्त करें
     */
    @Transactional(readOnly = true)
    public List<GiftReservationResponse> getReservationsByItemId(UUID itemId) {
        List<GiftReservation> reservations = reservationRepository.findByWishlistItemIdOrderByReservedAtDesc(itemId);
        return reservations.stream()
                .map(GiftReservationResponse::fromEntity)
                .toList();
    }
    
    /**
     * Get reservations for an event.
     * इवेंट के आरक्षण प्राप्त करें
     */
    @Transactional(readOnly = true)
    public PagedResponse<GiftReservationResponse> getReservationsByEventId(UUID eventId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<GiftReservation> reservations = reservationRepository.findByEventIdOrderByReservedAtDesc(eventId, pageable);
        
        List<GiftReservationResponse> content = reservations.getContent().stream()
                .map(GiftReservationResponse::fromEntity)
                .toList();
        
        return PagedResponse.of(content, page, size, reservations.getTotalElements());
    }
    
    /**
     * Get reservations by guest email.
     * अतिथि ईमेल द्वारा आरक्षण प्राप्त करें
     */
    @Transactional(readOnly = true)
    public PagedResponse<GiftReservationResponse> getReservationsByGuestEmail(String email, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<GiftReservation> reservations = reservationRepository.findByGuestEmailOrderByReservedAtDesc(email, pageable);
        
        List<GiftReservationResponse> content = reservations.getContent().stream()
                .map(GiftReservationResponse::fromEntity)
                .toList();
        
        return PagedResponse.of(content, page, size, reservations.getTotalElements());
    }
    
    /**
     * Mark reservation as purchased.
     * आरक्षण को खरीदा गया के रूप में चिह्नित करें
     */
    @Transactional
    public GiftReservationResponse markAsPurchased(UUID reservationId) {
        GiftReservation reservation = findReservationOrThrow(reservationId);
        
        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new BadRequestException(
                    "Only reserved items can be marked as purchased",
                    "केवल आरक्षित आइटम को खरीदा गया के रूप में चिह्नित किया जा सकता है"
            );
        }
        
        reservation.setStatus(ReservationStatus.PURCHASED);
        reservation.setPurchasedAt(LocalDateTime.now());
        reservation = reservationRepository.save(reservation);
        
        log.info("Reservation marked as purchased: {}", reservationId);
        
        // TODO: Update wishlist item in event-service
        // TODO: Send notification to host
        
        return GiftReservationResponse.fromEntity(reservation);
    }
    
    /**
     * Mark reservation as delivered.
     * आरक्षण को डिलीवर किया गया के रूप में चिह्नित करें
     */
    @Transactional
    public GiftReservationResponse markAsDelivered(UUID reservationId, String trackingNumber) {
        GiftReservation reservation = findReservationOrThrow(reservationId);
        
        reservation.setStatus(ReservationStatus.DELIVERED);
        reservation.setDeliveredAt(LocalDateTime.now());
        if (trackingNumber != null) {
            reservation.setTrackingNumber(trackingNumber);
        }
        reservation = reservationRepository.save(reservation);
        
        log.info("Reservation marked as delivered: {}", reservationId);
        
        // TODO: Update wishlist item to RECEIVED in event-service
        // TODO: Send thank you notification
        
        return GiftReservationResponse.fromEntity(reservation);
    }
    
    /**
     * Cancel a reservation.
     * आरक्षण रद्द करें
     */
    @Transactional
    public void cancelReservation(UUID reservationId) {
        GiftReservation reservation = findReservationOrThrow(reservationId);
        
        if (reservation.getStatus() == ReservationStatus.DELIVERED) {
            throw new BadRequestException(
                    "Delivered items cannot be cancelled",
                    "डिलीवर किए गए आइटम रद्द नहीं किए जा सकते"
            );
        }
        
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
        
        log.info("Reservation cancelled: {}", reservationId);
        
        // TODO: Release item in event-service
        // TODO: If payment was made, initiate refund
    }
    
    /**
     * Handle payment success for group gifting.
     * ग्रुप गिफ्टिंग के लिए भुगतान सफलता को संभालें
     */
    @Transactional
    public void handlePaymentSuccess(UUID reservationId, UUID paymentOrderId) {
        GiftReservation reservation = findReservationOrThrow(reservationId);
        
        reservation.setPaymentOrderId(paymentOrderId);
        reservation.setPaymentStatus(PaymentStatus.COMPLETED);
        reservationRepository.save(reservation);
        
        // TODO: Update wishlist item's group gifting amount in event-service
        log.info("Payment successful for reservation: {}", reservationId);
    }
    
    /**
     * Get total group contributions for an item.
     * आइटम के लिए कुल ग्रुप योगदान प्राप्त करें
     */
    @Transactional(readOnly = true)
    public BigDecimal getTotalGroupContributions(UUID itemId) {
        return reservationRepository.getTotalGroupContributions(itemId);
    }
    
    /**
     * Get total reserved quantity for an item.
     * आइटम के लिए कुल आरक्षित मात्रा प्राप्त करें
     */
    @Transactional(readOnly = true)
    public int getTotalReservedQuantity(UUID itemId) {
        return reservationRepository.getTotalReservedQuantity(itemId);
    }
    
    /**
     * Scheduled job to expire old reservations.
     * पुराने आरक्षण को समाप्त करने के लिए शेड्यूल्ड जॉब
     */
    @Scheduled(fixedRate = 3600000) // Every hour
    @Transactional
    public void expireOldReservations() {
        int expiredCount = reservationRepository.expireOldReservations(LocalDateTime.now());
        if (expiredCount > 0) {
            log.info("Expired {} old reservations", expiredCount);
            // TODO: Release items in event-service
        }
    }
    
    // ===== Helper Methods =====
    
    private GiftReservation findReservationOrThrow(UUID reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found: " + reservationId,
                        "आरक्षण नहीं मिला: " + reservationId
                ));
    }
}
