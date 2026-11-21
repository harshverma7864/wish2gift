package com.giftwish.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Kafka event for gift/fund related actions.
 * Published by gift-service, consumed by notification-service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GiftEvent {
    
    private UUID eventId;
    private GiftEventType eventType;
    
    // Gift/Fund Details
    private UUID itemId;           // wishlist_item_id or fund_id
    private String itemType;       // WISHLIST_ITEM, CASH_FUND
    private String itemName;
    private BigDecimal itemPrice;
    private String imageUrl;
    
    // Reservation/Contribution Details
    private UUID reservationId;
    private BigDecimal contributionAmount;
    private BigDecimal currentFundAmount;
    private BigDecimal targetFundAmount;
    private int fundPercentage;
    
    // Guest
    private UUID guestId;
    private String guestName;
    private String guestEmail;
    private String guestMessage;
    private boolean isAnonymous;
    
    // Host/Event
    private UUID hostId;
    private UUID eventId2;
    private String eventName;
    private String hostEmail;
    private String hostName;
    
    // Timestamps
    private LocalDateTime occurredAt;
    
    public enum GiftEventType {
        // Wishlist Item Events
        ITEM_RESERVED,
        ITEM_UNRESERVED,
        ITEM_MARKED_PURCHASED,
        ITEM_MARKED_DELIVERED,
        
        // Cash Fund Events
        FUND_CREATED,
        FUND_CONTRIBUTION_RECEIVED,
        FUND_MILESTONE_REACHED,  // 25%, 50%, 75%, 100%
        FUND_TARGET_REACHED,
        FUND_WITHDRAWN,
        
        // Group Gifting
        GROUP_GIFT_STARTED,
        GROUP_GIFT_CONTRIBUTION,
        GROUP_GIFT_COMPLETED
    }
}
