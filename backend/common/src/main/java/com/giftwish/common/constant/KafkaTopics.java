package com.giftwish.common.constant;

/**
 * Kafka topic names used across microservices.
 * Centralized to avoid typos and ensure consistency.
 */
public final class KafkaTopics {
    
    private KafkaTopics() {
        // Utility class - prevent instantiation
    }
    
    // ===== User Events =====
    public static final String USER_REGISTERED = "user.registered";
    public static final String USER_VERIFIED = "user.verified";
    public static final String USER_PROFILE_UPDATED = "user.profile.updated";
    
    // ===== Event (Wedding/Function) Events =====
    public static final String EVENT_CREATED = "event.created";
    public static final String EVENT_UPDATED = "event.updated";
    public static final String EVENT_CANCELLED = "event.cancelled";
    public static final String INVITATION_SENT = "event.invitation.sent";
    public static final String INVITATION_ACCEPTED = "event.invitation.accepted";
    
    // ===== Gift/Fund Events =====
    public static final String GIFT_RESERVED = "gift.reserved";
    public static final String GIFT_UNRESERVED = "gift.unreserved";
    public static final String GIFT_PURCHASED = "gift.purchased";
    public static final String FUND_CONTRIBUTION = "fund.contribution";
    public static final String FUND_MILESTONE = "fund.milestone";
    public static final String FUND_COMPLETED = "fund.completed";
    
    // ===== Payment Events =====
    public static final String PAYMENT_INITIATED = "payment.initiated";
    public static final String PAYMENT_SUCCESS = "payment.success";
    public static final String PAYMENT_FAILED = "payment.failed";
    public static final String REFUND_INITIATED = "payment.refund.initiated";
    public static final String REFUND_COMPLETED = "payment.refund.completed";
    public static final String PAYOUT_REQUESTED = "payment.payout.requested";
    public static final String PAYOUT_COMPLETED = "payment.payout.completed";
    
    // ===== Notification Events =====
    public static final String NOTIFICATION_EMAIL = "notification.email";
    public static final String NOTIFICATION_SMS = "notification.sms";
    public static final String NOTIFICATION_PUSH = "notification.push";
    
    // ===== Analytics Events =====
    public static final String ANALYTICS_PAGE_VIEW = "analytics.pageview";
    public static final String ANALYTICS_ACTION = "analytics.action";
}
