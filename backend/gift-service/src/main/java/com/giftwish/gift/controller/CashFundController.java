package com.giftwish.gift.controller;

import com.giftwish.common.dto.ApiResponse;
import com.giftwish.common.dto.PagedResponse;
import com.giftwish.gift.dto.*;
import com.giftwish.gift.service.CashFundService;
import com.giftwish.gift.service.CashFundService.FundStats;
import com.giftwish.gift.service.FeeCalculatorService;
import com.giftwish.gift.service.FeeCalculatorService.FeeBreakdown;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Cash Fund operations.
 * कैश फंड ऑपरेशन के लिए REST कंट्रोलर
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CashFundController {
    
    private final CashFundService fundService;
    private final FeeCalculatorService feeCalculator;
    
    // ===== Fund Management =====
    
    /**
     * Create a new cash fund.
     * POST /api/v1/events/{eventId}/funds
     */
    @PostMapping("/events/{eventId}/funds")
    public ResponseEntity<ApiResponse<CashFundResponse>> createFund(
            @PathVariable UUID eventId,
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody CashFundRequest request) {
        
        CashFundResponse fund = fundService.createFund(eventId, userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(fund));
    }
    
    /**
     * Get fund by ID.
     * GET /api/v1/funds/{fundId}
     */
    @GetMapping("/funds/{fundId}")
    public ResponseEntity<ApiResponse<CashFundResponse>> getFundById(@PathVariable UUID fundId) {
        CashFundResponse fund = fundService.getFundById(fundId);
        return ResponseEntity.ok(ApiResponse.success(fund));
    }
    
    /**
     * Get all funds for an event.
     * GET /api/v1/events/{eventId}/funds
     */
    @GetMapping("/events/{eventId}/funds")
    public ResponseEntity<ApiResponse<List<CashFundResponse>>> getFundsByEventId(
            @PathVariable UUID eventId) {
        
        List<CashFundResponse> funds = fundService.getFundsByEventId(eventId);
        return ResponseEntity.ok(ApiResponse.success(funds));
    }
    
    /**
     * Get active funds for an event (public - for guests).
     * GET /api/v1/events/{eventId}/funds/active
     */
    @GetMapping("/events/{eventId}/funds/active")
    public ResponseEntity<ApiResponse<List<CashFundResponse>>> getActiveFunds(
            @PathVariable UUID eventId) {
        
        List<CashFundResponse> funds = fundService.getActiveFunds(eventId);
        return ResponseEntity.ok(ApiResponse.success(funds));
    }
    
    /**
     * Update a fund.
     * PUT /api/v1/funds/{fundId}
     */
    @PutMapping("/funds/{fundId}")
    public ResponseEntity<ApiResponse<CashFundResponse>> updateFund(
            @PathVariable UUID fundId,
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody CashFundRequest request) {
        
        CashFundResponse fund = fundService.updateFund(fundId, userId, request);
        return ResponseEntity.ok(ApiResponse.success(fund,
                "Fund updated successfully",
                "फंड सफलतापूर्वक अपडेट किया गया"));
    }
    
    /**
     * Pause a fund.
     * POST /api/v1/funds/{fundId}/pause
     */
    @PostMapping("/funds/{fundId}/pause")
    public ResponseEntity<ApiResponse<CashFundResponse>> pauseFund(
            @PathVariable UUID fundId,
            @RequestHeader("X-User-Id") UUID userId) {
        
        CashFundResponse fund = fundService.pauseFund(fundId, userId);
        return ResponseEntity.ok(ApiResponse.success(fund,
                "Fund paused",
                "फंड रोका गया"));
    }
    
    /**
     * Resume a fund.
     * POST /api/v1/funds/{fundId}/resume
     */
    @PostMapping("/funds/{fundId}/resume")
    public ResponseEntity<ApiResponse<CashFundResponse>> resumeFund(
            @PathVariable UUID fundId,
            @RequestHeader("X-User-Id") UUID userId) {
        
        CashFundResponse fund = fundService.resumeFund(fundId, userId);
        return ResponseEntity.ok(ApiResponse.success(fund,
                "Fund resumed",
                "फंड फिर से शुरू किया गया"));
    }
    
    /**
     * Delete a fund.
     * DELETE /api/v1/funds/{fundId}
     */
    @DeleteMapping("/funds/{fundId}")
    public ResponseEntity<ApiResponse<Void>> deleteFund(
            @PathVariable UUID fundId,
            @RequestHeader("X-User-Id") UUID userId) {
        
        fundService.deleteFund(fundId, userId);
        return ResponseEntity.ok(ApiResponse.success(null,
                "Fund deleted",
                "फंड हटाया गया"));
    }
    
    /**
     * Get fund statistics for an event.
     * GET /api/v1/events/{eventId}/funds/stats
     */
    @GetMapping("/events/{eventId}/funds/stats")
    public ResponseEntity<ApiResponse<FundStats>> getFundStats(@PathVariable UUID eventId) {
        FundStats stats = fundService.getFundStats(eventId);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    // ===== Contributions =====
    
    /**
     * Make a contribution to a fund.
     * POST /api/v1/funds/{fundId}/contribute
     */
    @PostMapping("/funds/{fundId}/contribute")
    public ResponseEntity<ApiResponse<ContributionResponse>> contribute(
            @PathVariable UUID fundId,
            @RequestHeader(value = "X-User-Id", required = false) UUID guestId,
            @Valid @RequestBody ContributionRequest request) {
        
        ContributionResponse contribution = fundService.contribute(fundId, guestId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(contribution,
                        "Contribution initiated. Please complete payment.",
                        "योगदान शुरू किया गया। कृपया भुगतान पूरा करें।"));
    }
    
    /**
     * Get contributions for a fund.
     * GET /api/v1/funds/{fundId}/contributions
     */
    @GetMapping("/funds/{fundId}/contributions")
    public ResponseEntity<ApiResponse<PagedResponse<ContributionResponse>>> getContributions(
            @PathVariable UUID fundId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        PagedResponse<ContributionResponse> contributions = fundService.getContributions(fundId, page, size);
        return ResponseEntity.ok(ApiResponse.success(contributions));
    }
    
    /**
     * Get recent contributions (public).
     * GET /api/v1/funds/{fundId}/contributions/recent
     */
    @GetMapping("/funds/{fundId}/contributions/recent")
    public ResponseEntity<ApiResponse<List<ContributionResponse>>> getRecentContributions(
            @PathVariable UUID fundId,
            @RequestParam(defaultValue = "5") int limit) {
        
        List<ContributionResponse> contributions = fundService.getRecentContributions(fundId, limit);
        return ResponseEntity.ok(ApiResponse.success(contributions));
    }
    
    // ===== Fee Calculator =====
    
    /**
     * Calculate fees for a given amount.
     * GET /api/v1/fees/calculate?amount=1000
     */
    @GetMapping("/fees/calculate")
    public ResponseEntity<ApiResponse<FeeBreakdown>> calculateFees(
            @RequestParam BigDecimal amount) {
        
        FeeBreakdown fees = feeCalculator.calculateFees(amount);
        return ResponseEntity.ok(ApiResponse.success(fees));
    }
    
    /**
     * Get fee summary (human readable).
     * GET /api/v1/fees/summary?amount=1000
     */
    @GetMapping("/fees/summary")
    public ResponseEntity<ApiResponse<FeeSummary>> getFeeSummary(
            @RequestParam BigDecimal amount) {
        
        FeeSummary summary = FeeSummary.builder()
                .english(feeCalculator.getFeeSummary(amount))
                .hindi(feeCalculator.getFeeSummaryHindi(amount))
                .breakdown(feeCalculator.calculateFees(amount))
                .build();
        
        return ResponseEntity.ok(ApiResponse.success(summary));
    }
    
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class FeeSummary {
        private String english;
        private String hindi;
        private FeeBreakdown breakdown;
    }
}
