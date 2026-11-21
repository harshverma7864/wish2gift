package com.giftwish.gift.repository;

import com.giftwish.gift.entity.GiftReservation;
import com.giftwish.gift.entity.GiftReservation.ReservationType;
import com.giftwish.gift.entity.GiftReservation.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GiftReservationRepository extends JpaRepository<GiftReservation, UUID> {
    
    // Find by wishlist item
    List<GiftReservation> findByWishlistItemIdOrderByReservedAtDesc(UUID wishlistItemId);
    
    List<GiftReservation> findByWishlistItemIdAndStatus(UUID wishlistItemId, ReservationStatus status);
    
    // Find by event
    Page<GiftReservation> findByEventIdOrderByReservedAtDesc(UUID eventId, Pageable pageable);
    
    // Find by guest
    List<GiftReservation> findByGuestIdOrderByReservedAtDesc(UUID guestId);
    
    Page<GiftReservation> findByGuestEmailOrderByReservedAtDesc(String email, Pageable pageable);
    
    // Find by reservation type
    List<GiftReservation> findByWishlistItemIdAndReservationType(UUID wishlistItemId, ReservationType type);
    
    // Find by payment order
    Optional<GiftReservation> findByPaymentOrderId(UUID paymentOrderId);
    
    // Count reservations
    long countByWishlistItemId(UUID wishlistItemId);
    
    long countByEventId(UUID eventId);
    
    long countByEventIdAndStatus(UUID eventId, ReservationStatus status);
    
    // Sum of group gifting contributions for an item
    @Query("SELECT COALESCE(SUM(r.contributionAmount), 0) FROM GiftReservation r " +
           "WHERE r.wishlistItemId = :itemId AND r.reservationType = 'GROUP_GIFTING' " +
           "AND r.paymentStatus = 'COMPLETED'")
    BigDecimal getTotalGroupContributions(@Param("itemId") UUID itemId);
    
    // Total reserved quantity for an item
    @Query("SELECT COALESCE(SUM(r.quantity), 0) FROM GiftReservation r " +
           "WHERE r.wishlistItemId = :itemId AND r.reservationType = 'FULL' " +
           "AND r.status IN ('RESERVED', 'PURCHASED')")
    int getTotalReservedQuantity(@Param("itemId") UUID itemId);
    
    // Expired reservations (for cleanup job)
    @Query("SELECT r FROM GiftReservation r WHERE r.status = 'RESERVED' " +
           "AND r.expiresAt < :now")
    List<GiftReservation> findExpiredReservations(@Param("now") LocalDateTime now);
    
    // Mark expired reservations
    @Modifying
    @Query("UPDATE GiftReservation r SET r.status = 'EXPIRED' " +
           "WHERE r.status = 'RESERVED' AND r.expiresAt < :now")
    int expireOldReservations(@Param("now") LocalDateTime now);
    
    // Check if guest already reserved
    boolean existsByWishlistItemIdAndGuestEmailAndStatusIn(
            UUID wishlistItemId, String guestEmail, List<ReservationStatus> statuses);
}
