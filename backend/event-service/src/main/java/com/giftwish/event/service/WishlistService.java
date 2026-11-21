package com.giftwish.event.service;

import com.giftwish.common.exception.ResourceNotFoundException;
import com.giftwish.event.dto.WishlistItemRequest;
import com.giftwish.event.dto.WishlistItemResponse;
import com.giftwish.event.entity.Event;
import com.giftwish.event.entity.WishlistItem;
import com.giftwish.event.entity.WishlistItem.ItemStatus;
import com.giftwish.event.repository.EventRepository;
import com.giftwish.event.repository.WishlistItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing wishlist items.
 * विशलिस्ट आइटम प्रबंधन के लिए सेवा
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WishlistService {
    
    private final WishlistItemRepository wishlistRepository;
    private final EventRepository eventRepository;
    
    /**
     * Add item to wishlist.
     * विशलिस्ट में आइटम जोड़ें
     */
    @Transactional
    public WishlistItemResponse addItem(UUID eventId, WishlistItemRequest request) {
        Event event = findEventOrThrow(eventId);
        
        int maxOrder = wishlistRepository.getMaxDisplayOrder(eventId);
        
        WishlistItem item = WishlistItem.builder()
                .event(event)
                .name(request.getName())
                .nameHindi(request.getNameHindi())
                .description(request.getDescription())
                .descriptionHindi(request.getDescriptionHindi())
                .category(request.getCategory())
                .brand(request.getBrand())
                .model(request.getModel())
                .price(request.getPrice())
                .purchaseUrl(request.getPurchaseUrl())
                .storeName(request.getStoreName())
                .imageUrl(request.getImageUrl())
                .quantityNeeded(request.getQuantityNeeded())
                .allowGroupGifting(request.isAllowGroupGifting())
                .groupGiftingMinContribution(request.getGroupGiftingMinContribution())
                .priority(request.getPriority())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : maxOrder + 1)
                .status(ItemStatus.AVAILABLE)
                .build();
        
        item = wishlistRepository.save(item);
        log.info("Wishlist item added: {} to event: {}", item.getId(), eventId);
        
        return WishlistItemResponse.fromEntity(item);
    }
    
    /**
     * Get all items for an event.
     * इवेंट के सभी आइटम प्राप्त करें
     */
    @Transactional(readOnly = true)
    public List<WishlistItemResponse> getItemsByEventId(UUID eventId) {
        List<WishlistItem> items = wishlistRepository.findByEventIdOrderByDisplayOrderAsc(eventId);
        return items.stream()
                .map(WishlistItemResponse::fromEntity)
                .toList();
    }
    
    /**
     * Get available items only.
     * केवल उपलब्ध आइटम प्राप्त करें
     */
    @Transactional(readOnly = true)
    public List<WishlistItemResponse> getAvailableItems(UUID eventId) {
        List<WishlistItem> items = wishlistRepository.findAvailableItemsByEventId(eventId);
        return items.stream()
                .map(WishlistItemResponse::fromEntity)
                .toList();
    }
    
    /**
     * Get item by ID.
     * ID द्वारा आइटम प्राप्त करें
     */
    @Transactional(readOnly = true)
    public WishlistItemResponse getItemById(UUID itemId) {
        WishlistItem item = findItemOrThrow(itemId);
        return WishlistItemResponse.fromEntity(item);
    }
    
    /**
     * Update wishlist item.
     * विशलिस्ट आइटम अपडेट करें
     */
    @Transactional
    public WishlistItemResponse updateItem(UUID itemId, WishlistItemRequest request) {
        WishlistItem item = findItemOrThrow(itemId);
        
        if (request.getName() != null) item.setName(request.getName());
        if (request.getNameHindi() != null) item.setNameHindi(request.getNameHindi());
        if (request.getDescription() != null) item.setDescription(request.getDescription());
        if (request.getDescriptionHindi() != null) item.setDescriptionHindi(request.getDescriptionHindi());
        if (request.getCategory() != null) item.setCategory(request.getCategory());
        if (request.getBrand() != null) item.setBrand(request.getBrand());
        if (request.getModel() != null) item.setModel(request.getModel());
        if (request.getPrice() != null) item.setPrice(request.getPrice());
        if (request.getPurchaseUrl() != null) item.setPurchaseUrl(request.getPurchaseUrl());
        if (request.getStoreName() != null) item.setStoreName(request.getStoreName());
        if (request.getImageUrl() != null) item.setImageUrl(request.getImageUrl());
        item.setQuantityNeeded(request.getQuantityNeeded());
        item.setAllowGroupGifting(request.isAllowGroupGifting());
        if (request.getGroupGiftingMinContribution() != null) {
            item.setGroupGiftingMinContribution(request.getGroupGiftingMinContribution());
        }
        if (request.getPriority() != null) item.setPriority(request.getPriority());
        if (request.getDisplayOrder() != null) item.setDisplayOrder(request.getDisplayOrder());
        
        item = wishlistRepository.save(item);
        log.info("Wishlist item updated: {}", itemId);
        
        return WishlistItemResponse.fromEntity(item);
    }
    
    /**
     * Delete wishlist item.
     * विशलिस्ट आइटम हटाएं
     */
    @Transactional
    public void deleteItem(UUID itemId) {
        WishlistItem item = findItemOrThrow(itemId);
        item.setStatus(ItemStatus.UNAVAILABLE);
        wishlistRepository.save(item);
        log.info("Wishlist item removed: {}", itemId);
    }
    
    /**
     * Get items by category.
     * श्रेणी द्वारा आइटम प्राप्त करें
     */
    @Transactional(readOnly = true)
    public List<WishlistItemResponse> getItemsByCategory(UUID eventId, String category) {
        List<WishlistItem> items = wishlistRepository.findByEventIdAndCategory(eventId, category);
        return items.stream()
                .map(WishlistItemResponse::fromEntity)
                .toList();
    }
    
    /**
     * Get categories for an event.
     * इवेंट के लिए श्रेणियां प्राप्त करें
     */
    @Transactional(readOnly = true)
    public List<String> getCategories(UUID eventId) {
        return wishlistRepository.findCategoriesByEventId(eventId);
    }
    
    /**
     * Get group gifting items.
     * ग्रुप गिफ्टिंग आइटम प्राप्त करें
     */
    @Transactional(readOnly = true)
    public List<WishlistItemResponse> getGroupGiftingItems(UUID eventId) {
        List<WishlistItem> items = wishlistRepository.findGroupGiftingItems(eventId);
        return items.stream()
                .map(WishlistItemResponse::fromEntity)
                .toList();
    }
    
    /**
     * Update item status.
     * आइटम स्थिति अपडेट करें
     */
    @Transactional
    public WishlistItemResponse updateItemStatus(UUID itemId, ItemStatus status) {
        WishlistItem item = findItemOrThrow(itemId);
        item.setStatus(status);
        item = wishlistRepository.save(item);
        return WishlistItemResponse.fromEntity(item);
    }
    
    /**
     * Add group gifting contribution (called from gift-service).
     * ग्रुप गिफ्टिंग योगदान जोड़ें
     */
    @Transactional
    public void addGroupContribution(UUID itemId, BigDecimal amount) {
        WishlistItem item = findItemOrThrow(itemId);
        
        if (!item.isAllowGroupGifting()) {
            throw new IllegalStateException("Group gifting not allowed for this item");
        }
        
        item.setGroupGiftingCollected(item.getGroupGiftingCollected().add(amount));
        
        // Update status if fully funded
        if (item.isFullyFunded()) {
            item.setStatus(ItemStatus.RESERVED);
        } else {
            item.setStatus(ItemStatus.PARTIALLY_FUNDED);
        }
        
        wishlistRepository.save(item);
        log.info("Group contribution of {} added to item: {}", amount, itemId);
    }
    
    /**
     * Reserve item (full reservation).
     * आइटम आरक्षित करें
     */
    @Transactional
    public void reserveItem(UUID itemId, int quantity) {
        WishlistItem item = findItemOrThrow(itemId);
        
        if (item.getAvailableQuantity() < quantity) {
            throw new IllegalStateException("Not enough quantity available");
        }
        
        item.setQuantityReserved(item.getQuantityReserved() + quantity);
        
        if (item.isFullyReserved()) {
            item.setStatus(ItemStatus.RESERVED);
        }
        
        wishlistRepository.save(item);
        log.info("Item {} reserved, quantity: {}", itemId, quantity);
    }
    
    /**
     * Get wishlist statistics.
     * विशलिस्ट आंकड़े प्राप्त करें
     */
    @Transactional(readOnly = true)
    public WishlistStats getWishlistStats(UUID eventId) {
        BigDecimal totalValue = wishlistRepository.getTotalWishlistValue(eventId);
        BigDecimal reservedValue = wishlistRepository.getReservedValue(eventId);
        long totalCount = wishlistRepository.countByEventId(eventId);
        long availableCount = wishlistRepository.countByEventIdAndStatus(eventId, ItemStatus.AVAILABLE);
        long reservedCount = wishlistRepository.countByEventIdAndStatus(eventId, ItemStatus.RESERVED);
        
        return WishlistStats.builder()
                .totalItems((int) totalCount)
                .availableItems((int) availableCount)
                .reservedItems((int) reservedCount)
                .totalValue(totalValue != null ? totalValue : BigDecimal.ZERO)
                .reservedValue(reservedValue != null ? reservedValue : BigDecimal.ZERO)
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
    
    private WishlistItem findItemOrThrow(UUID itemId) {
        return wishlistRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Wishlist item not found: " + itemId,
                        "विशलिस्ट आइटम नहीं मिला: " + itemId
                ));
    }
    
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class WishlistStats {
        private int totalItems;
        private int availableItems;
        private int reservedItems;
        private BigDecimal totalValue;
        private BigDecimal reservedValue;
    }
}
