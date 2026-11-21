package com.giftwish.event.controller;

import com.giftwish.common.dto.ApiResponse;
import com.giftwish.event.dto.WishlistItemRequest;
import com.giftwish.event.dto.WishlistItemResponse;
import com.giftwish.event.entity.WishlistItem.ItemStatus;
import com.giftwish.event.service.WishlistService;
import com.giftwish.event.service.WishlistService.WishlistStats;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Wishlist operations.
 * विशलिस्ट ऑपरेशन के लिए REST कंट्रोलर
 */
@RestController
@RequestMapping("/api/v1/events/{eventId}/wishlist")
@RequiredArgsConstructor
public class WishlistController {
    
    private final WishlistService wishlistService;
    
    /**
     * Add item to wishlist.
     * POST /api/v1/events/{eventId}/wishlist
     */
    @PostMapping
    public ResponseEntity<ApiResponse<WishlistItemResponse>> addItem(
            @PathVariable UUID eventId,
            @Valid @RequestBody WishlistItemRequest request) {
        
        WishlistItemResponse item = wishlistService.addItem(eventId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(item));
    }
    
    /**
     * Get all wishlist items.
     * GET /api/v1/events/{eventId}/wishlist
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<WishlistItemResponse>>> getAllItems(
            @PathVariable UUID eventId) {
        
        List<WishlistItemResponse> items = wishlistService.getItemsByEventId(eventId);
        return ResponseEntity.ok(ApiResponse.success(items));
    }
    
    /**
     * Get available items only (for guests).
     * GET /api/v1/events/{eventId}/wishlist/available
     */
    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<WishlistItemResponse>>> getAvailableItems(
            @PathVariable UUID eventId) {
        
        List<WishlistItemResponse> items = wishlistService.getAvailableItems(eventId);
        return ResponseEntity.ok(ApiResponse.success(items));
    }
    
    /**
     * Get item by ID.
     * GET /api/v1/events/{eventId}/wishlist/{itemId}
     */
    @GetMapping("/{itemId}")
    public ResponseEntity<ApiResponse<WishlistItemResponse>> getItem(
            @PathVariable UUID eventId,
            @PathVariable UUID itemId) {
        
        WishlistItemResponse item = wishlistService.getItemById(itemId);
        return ResponseEntity.ok(ApiResponse.success(item));
    }
    
    /**
     * Update wishlist item.
     * PUT /api/v1/events/{eventId}/wishlist/{itemId}
     */
    @PutMapping("/{itemId}")
    public ResponseEntity<ApiResponse<WishlistItemResponse>> updateItem(
            @PathVariable UUID eventId,
            @PathVariable UUID itemId,
            @Valid @RequestBody WishlistItemRequest request) {
        
        WishlistItemResponse item = wishlistService.updateItem(itemId, request);
        return ResponseEntity.ok(ApiResponse.success(item,
                "Item updated successfully",
                "आइटम सफलतापूर्वक अपडेट किया गया"));
    }
    
    /**
     * Delete wishlist item.
     * DELETE /api/v1/events/{eventId}/wishlist/{itemId}
     */
    @DeleteMapping("/{itemId}")
    public ResponseEntity<ApiResponse<Void>> deleteItem(
            @PathVariable UUID eventId,
            @PathVariable UUID itemId) {
        
        wishlistService.deleteItem(itemId);
        return ResponseEntity.ok(ApiResponse.success(null,
                "Item removed from wishlist",
                "आइटम विशलिस्ट से हटाया गया"));
    }
    
    /**
     * Get items by category.
     * GET /api/v1/events/{eventId}/wishlist/category/{category}
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<WishlistItemResponse>>> getItemsByCategory(
            @PathVariable UUID eventId,
            @PathVariable String category) {
        
        List<WishlistItemResponse> items = wishlistService.getItemsByCategory(eventId, category);
        return ResponseEntity.ok(ApiResponse.success(items));
    }
    
    /**
     * Get all categories.
     * GET /api/v1/events/{eventId}/wishlist/categories
     */
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<String>>> getCategories(
            @PathVariable UUID eventId) {
        
        List<String> categories = wishlistService.getCategories(eventId);
        return ResponseEntity.ok(ApiResponse.success(categories));
    }
    
    /**
     * Get group gifting items.
     * GET /api/v1/events/{eventId}/wishlist/group-gifting
     */
    @GetMapping("/group-gifting")
    public ResponseEntity<ApiResponse<List<WishlistItemResponse>>> getGroupGiftingItems(
            @PathVariable UUID eventId) {
        
        List<WishlistItemResponse> items = wishlistService.getGroupGiftingItems(eventId);
        return ResponseEntity.ok(ApiResponse.success(items));
    }
    
    /**
     * Update item status (host marking as received, etc.).
     * PATCH /api/v1/events/{eventId}/wishlist/{itemId}/status
     */
    @PatchMapping("/{itemId}/status")
    public ResponseEntity<ApiResponse<WishlistItemResponse>> updateItemStatus(
            @PathVariable UUID eventId,
            @PathVariable UUID itemId,
            @RequestParam ItemStatus status) {
        
        WishlistItemResponse item = wishlistService.updateItemStatus(itemId, status);
        return ResponseEntity.ok(ApiResponse.success(item,
                "Item status updated",
                "आइटम स्थिति अपडेट की गई"));
    }
    
    /**
     * Get wishlist statistics.
     * GET /api/v1/events/{eventId}/wishlist/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<WishlistStats>> getWishlistStats(
            @PathVariable UUID eventId) {
        
        WishlistStats stats = wishlistService.getWishlistStats(eventId);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
