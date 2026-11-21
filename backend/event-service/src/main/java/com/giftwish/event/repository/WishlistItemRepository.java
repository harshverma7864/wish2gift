package com.giftwish.event.repository;

import com.giftwish.event.entity.WishlistItem;
import com.giftwish.event.entity.WishlistItem.ItemStatus;
import com.giftwish.event.entity.WishlistItem.ItemPriority;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface WishlistItemRepository extends JpaRepository<WishlistItem, UUID> {
    
    // Find items by event
    List<WishlistItem> findByEventIdOrderByDisplayOrderAsc(UUID eventId);
    
    Page<WishlistItem> findByEventId(UUID eventId, Pageable pageable);
    
    // Find available items only
    @Query("SELECT w FROM WishlistItem w WHERE w.event.id = :eventId AND w.status = 'AVAILABLE' ORDER BY w.displayOrder ASC")
    List<WishlistItem> findAvailableItemsByEventId(@Param("eventId") UUID eventId);
    
    // Find items by status
    List<WishlistItem> findByEventIdAndStatus(UUID eventId, ItemStatus status);
    
    // Find items by category
    List<WishlistItem> findByEventIdAndCategory(UUID eventId, String category);
    
    // Find items by priority
    List<WishlistItem> findByEventIdAndPriority(UUID eventId, ItemPriority priority);
    
    // Find items with group gifting enabled
    @Query("SELECT w FROM WishlistItem w WHERE w.event.id = :eventId AND w.allowGroupGifting = true AND w.status IN ('AVAILABLE', 'PARTIALLY_FUNDED')")
    List<WishlistItem> findGroupGiftingItems(@Param("eventId") UUID eventId);
    
    // Count items
    long countByEventId(UUID eventId);
    
    long countByEventIdAndStatus(UUID eventId, ItemStatus status);
    
    // Get total wishlist value
    @Query("SELECT COALESCE(SUM(w.price * w.quantityNeeded), 0) FROM WishlistItem w WHERE w.event.id = :eventId")
    BigDecimal getTotalWishlistValue(@Param("eventId") UUID eventId);
    
    // Get reserved/purchased value
    @Query("SELECT COALESCE(SUM(w.price * w.quantityReserved), 0) FROM WishlistItem w WHERE w.event.id = :eventId")
    BigDecimal getReservedValue(@Param("eventId") UUID eventId);
    
    // Update reservation count
    @Modifying
    @Query("UPDATE WishlistItem w SET w.quantityReserved = w.quantityReserved + :quantity WHERE w.id = :itemId")
    void incrementReservationCount(@Param("itemId") UUID itemId, @Param("quantity") int quantity);
    
    // Update group gifting amount
    @Modifying
    @Query("UPDATE WishlistItem w SET w.groupGiftingCollected = w.groupGiftingCollected + :amount WHERE w.id = :itemId")
    void addGroupGiftingContribution(@Param("itemId") UUID itemId, @Param("amount") BigDecimal amount);
    
    // Get distinct categories for an event
    @Query("SELECT DISTINCT w.category FROM WishlistItem w WHERE w.event.id = :eventId AND w.category IS NOT NULL ORDER BY w.category")
    List<String> findCategoriesByEventId(@Param("eventId") UUID eventId);
    
    // Get max display order for new item
    @Query("SELECT COALESCE(MAX(w.displayOrder), 0) FROM WishlistItem w WHERE w.event.id = :eventId")
    int getMaxDisplayOrder(@Param("eventId") UUID eventId);
}
