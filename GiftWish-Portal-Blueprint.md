# 🎁 GiftWish Portal - Complete Project Blueprint

> A digital platform connecting event hosts (bride/groom/family) with guests, enabling transparent gift coordination to eliminate duplicate gifts and ensure meaningful contributions.

---

## Table of Contents
1. [Problem Analysis](#1-problem-analysis--solution-design)
2. [Core Features](#2-core-features-mvp)
3. [Cash Funds & Experience Pools](#3-cash-funds--experience-pools-honeymoon-trip-funds)
4. [💳 Payment System (Razorpay/UPI)](#4-payment-system-razorpayupi---भुगतान-प्रणाली)
5. [🔍 Observability & Monitoring](#5-observability--monitoring---निगरानी-प्रणाली)
6. [⚠️ Failure Points & Resilience](#6-failure-points--resilience---विफलता-बिंदु)
7. [🌐 Multi-Language Support (Hindi)](#7-multi-language-support-hindi---बहुभाषी-समर्थन)
8. [Tech Stack Decisions](#8-tech-stack-decisions-the-why)
9. [System Architecture](#9-system-architecture)
10. [Database Design](#10-database-design)
11. [User Journeys](#11-user-journeys)
12. [Critical Flows](#12-critical-flows)
13. [State Machines](#13-state-machines)
14. [DSA & System Design Concepts](#14-dsa--system-design-concepts)
15. [API Design](#15-api-design)
16. [Development Timeline](#16-development-timeline)
17. [Folder Structure](#17-folder-structure)
18. [Learning Outcomes](#18-learning-outcomes)

---

## 1. Problem Analysis & Solution Design

### The Problems We're Solving

| Problem | Impact | Our Solution |
|---------|--------|--------------|
| Duplicate gifts | Waste of money, awkward exchanges | Centralized wishlist with real-time availability |
| Gift uncertainty | Guests stressed about what to buy | Curated wishlists with preferences |
| Budget mismatch | Expensive gifts unaffordable, cheap feels inadequate | Group gifting & contribution pools |
| No tracking | Hosts can't thank properly | Complete gift tracking & thank-you management |
| Scattered info | Event details spread across WhatsApp, cards | Single source of truth for all event info |

### Target Users

```
┌─────────────────────────────────────────────────────────────────┐
│                        TARGET USERS                             │
├─────────────────┬─────────────────────┬─────────────────────────┤
│   EVENT HOSTS   │       GUESTS        │        ADMINS           │
│   👰🤵          │        👥           │         🔧              │
├─────────────────┼─────────────────────┼─────────────────────────┤
│ • Couples       │ • Family members    │ • Platform managers     │
│ • Families      │ • Friends           │ • Support staff         │
│ • Event planners│ • Colleagues        │ • Content moderators    │
└─────────────────┴─────────────────────┴─────────────────────────┘
```

---

## 2. Core Features (MVP)

### Phase 1: Foundation (Weeks 1-4)
- [ ] User authentication & authorization (JWT + OAuth2)
- [ ] Event creation and management
- [ ] Basic wishlist functionality
- [ ] Guest invitation system

### Phase 2: Core Experience (Weeks 5-8)
- [ ] Gift reservation system
- [ ] Group gifting / contribution pools
- [ ] Real-time notifications
- [ ] Event timeline & details

### Phase 3: Enhanced Features (Weeks 9-12)
- [ ] Payment integration
- [ ] Analytics dashboard
- [ ] Mobile-responsive design
- [ ] Email/SMS notifications via Kafka

### Phase 4: Scale & Polish (Weeks 13-16)
- [ ] Kubernetes deployment
- [ ] Performance optimization
- [ ] Admin panel
- [ ] Social sharing

---

## 3. Cash Funds & Experience Pools (Honeymoon/Trip Funds)

### The Feature You Asked About! 🏝️

This is one of the **MOST IMPORTANT** features of the platform. Modern couples often:
- Already have household items
- Prefer experiences over physical gifts
- Want to fund a honeymoon, home down payment, or special trip

### Types of Funds Supported

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    FUND TYPES (CASH POOLS)                              │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────┬─────────────────┬─────────────────┬─────────────────┐
│  🏝️ HONEYMOON   │  🏠 HOME FUND   │  💑 DATE NIGHTS │  🎓 EDUCATION   │
│     FUND        │                 │                 │     FUND        │
├─────────────────┼─────────────────┼─────────────────┼─────────────────┤
│ Target: ₹4 Lakh │ Target: ₹10 Lakh│ Target: ₹50K    │ Target: ₹2 Lakh │
│ For: Maldives   │ For: Down       │ For: 10 special │ For: Course/    │
│ trip            │ payment         │ date nights     │ Training        │
├─────────────────┼─────────────────┼─────────────────┼─────────────────┤
│ Min: ₹500       │ Min: ₹1000      │ Min: ₹500       │ Min: ₹500       │
│ No Max Limit    │ No Max Limit    │ No Max Limit    │ No Max Limit    │
└─────────────────┴─────────────────┴─────────────────┴─────────────────┘

                        OTHER POPULAR FUNDS:
    ┌──────────────────────────────────────────────────────────┐
    │  🚗 Car Fund    │  👶 Baby Fund    │  🏡 Renovation     │
    │  🎭 Experience  │  💍 Anniversary  │  📸 Photo/Video    │
    └──────────────────────────────────────────────────────────┘
```

### How It Works (User Flow)

```
┌─────────────────────────────────────────────────────────────────────────┐
│              HONEYMOON FUND FLOW - ₹4,00,000 Target                     │
└─────────────────────────────────────────────────────────────────────────┘

    HOST CREATES FUND:
    ┌─────────────────────────────────────────────────────────────────┐
    │  🏝️ Honeymoon in Maldives                                       │
    │  ───────────────────────────────────────────────────────────────│
    │  "Help us make our dream honeymoon come true! We're planning    │
    │   a week in the Maldives - your contribution will go towards    │
    │   our overwater villa, scuba diving, and romantic dinners."     │
    │                                                                 │
    │  Target Amount: ₹4,00,000                                       │
    │  Minimum Contribution: ₹500                                     │
    │  Allow any amount: ✓                                            │
    │  Show progress bar: ✓                                           │
    │  Show contributor names: ✓ (or anonymous option)                │
    └─────────────────────────────────────────────────────────────────┘

    GUEST VIEW:
    ┌─────────────────────────────────────────────────────────────────┐
    │  🏝️ Honeymoon in Maldives                                       │
    │  ───────────────────────────────────────────────────────────────│
    │                                                                 │
    │  Progress: ████████████░░░░░░░░░░░░░░░░░░  ₹2,45,000 / ₹4,00,000│
    │                                                    (61%)        │
    │                                                                 │
    │  Recent Contributions:                                          │
    │  • Sharma Family - ₹25,000 💝                                   │
    │  • Anonymous - ₹10,000                                          │
    │  • Priya & Rahul - ₹15,000 "Have an amazing trip!"              │
    │  • College Friends Group - ₹50,000 🎉                           │
    │                                                                 │
    │  ┌─────────────────────────────────────────────────────────┐    │
    │  │  Enter your contribution amount:                        │    │
    │  │  ┌──────────────────────────────────────────────────┐   │    │
    │  │  │ ₹ [___________]                                  │   │    │
    │  │  └──────────────────────────────────────────────────┘   │    │
    │  │                                                         │    │
    │  │  Quick amounts: [₹1,000] [₹2,500] [₹5,000] [₹10,000]   │    │
    │  │                                                         │    │
    │  │  Add a message (optional):                              │    │
    │  │  ┌──────────────────────────────────────────────────┐   │    │
    │  │  │ Wishing you both a lifetime of adventures!       │   │    │
    │  │  └──────────────────────────────────────────────────┘   │    │
    │  │                                                         │    │
    │  │  [ ] Keep my contribution anonymous                     │    │
    │  │                                                         │    │
    │  │          [ 💳 CONTRIBUTE NOW ]                          │    │
    │  └─────────────────────────────────────────────────────────┘    │
    └─────────────────────────────────────────────────────────────────┘
```

### Database Schema for Cash Funds

```sql
-- Separate table for Cash Funds (different from physical wishlist items)
CREATE TABLE cash_funds (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id              UUID REFERENCES events(id),
    
    -- Fund Details
    name                  VARCHAR(200) NOT NULL,  -- "Honeymoon in Maldives"
    description           TEXT,                   -- Detailed description
    cover_image_url       VARCHAR(500),           -- Beautiful image
    fund_type             VARCHAR(50),            -- HONEYMOON, HOME, EXPERIENCE, CUSTOM
    
    -- Financial
    target_amount         DECIMAL(12,2) NOT NULL, -- ₹4,00,000
    current_amount        DECIMAL(12,2) DEFAULT 0,
    minimum_contribution  DECIMAL(10,2) DEFAULT 500,
    currency              VARCHAR(3) DEFAULT 'INR',
    
    -- Settings
    allow_overfunding     BOOLEAN DEFAULT TRUE,   -- Allow contributions beyond target
    show_progress         BOOLEAN DEFAULT TRUE,   -- Show progress bar to guests
    show_contributors     BOOLEAN DEFAULT TRUE,   -- Show who contributed
    show_amounts          BOOLEAN DEFAULT FALSE,  -- Show individual amounts
    allow_anonymous       BOOLEAN DEFAULT TRUE,   -- Let guests hide their name
    
    -- Status
    status                VARCHAR(20) DEFAULT 'ACTIVE',  -- ACTIVE, PAUSED, COMPLETED, WITHDRAWN
    
    -- Timestamps
    created_at            TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Contributions to cash funds
CREATE TABLE fund_contributions (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    fund_id               UUID REFERENCES cash_funds(id),
    guest_id              UUID REFERENCES users(id),
    
    -- Contribution details
    amount                DECIMAL(10,2) NOT NULL,
    message               TEXT,                   -- "Have an amazing trip!"
    is_anonymous          BOOLEAN DEFAULT FALSE,
    
    -- Payment tracking
    payment_status        VARCHAR(20) DEFAULT 'PENDING',  -- PENDING, PROCESSING, COMPLETED, FAILED, REFUNDED
    payment_provider      VARCHAR(50),            -- RAZORPAY, STRIPE, UPI
    transaction_id        VARCHAR(100),
    payment_method        VARCHAR(50),            -- UPI, CARD, NETBANKING, WALLET
    
    -- Timestamps
    contributed_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    payment_completed_at  TIMESTAMP
);

-- Index for quick fund balance calculations
CREATE INDEX idx_fund_contributions_fund_status 
ON fund_contributions(fund_id, payment_status);
```

### API Endpoints for Cash Funds

```
┌─────────────────────────────────────────────────────────────────────────┐
│ CASH FUNDS API                                                          │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│ # Host Operations                                                       │
│ POST   /events/{eventId}/funds              - Create new cash fund      │
│ GET    /events/{eventId}/funds              - List all funds for event  │
│ PUT    /funds/{fundId}                      - Update fund details       │
│ DELETE /funds/{fundId}                      - Delete/archive fund       │
│ POST   /funds/{fundId}/pause                - Pause accepting contrib   │
│ POST   /funds/{fundId}/resume               - Resume fund               │
│ POST   /funds/{fundId}/withdraw             - Request fund withdrawal   │
│                                                                         │
│ # Guest Operations                                                      │
│ GET    /funds/{fundId}                      - Get fund details          │
│ GET    /funds/{fundId}/contributions        - List contributions (if    │
│                                               show_contributors=true)   │
│ POST   /funds/{fundId}/contribute           - Make a contribution       │
│                                                                         │
│ # Analytics (Host only)                                                 │
│ GET    /funds/{fundId}/analytics            - Contribution stats        │
│ GET    /funds/{fundId}/export               - Export contributor list   │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘

Example: Create a Honeymoon Fund
─────────────────────────────────
POST /api/v1/events/{eventId}/funds
{
    "name": "Honeymoon in Maldives",
    "description": "Help us make our dream honeymoon...",
    "fundType": "HONEYMOON",
    "targetAmount": 400000,
    "minimumContribution": 500,
    "currency": "INR",
    "allowOverfunding": true,
    "showProgress": true,
    "showContributors": true,
    "showAmounts": false,
    "allowAnonymous": true,
    "coverImageUrl": "https://..."
}

Example: Make a Contribution
────────────────────────────
POST /api/v1/funds/{fundId}/contribute
{
    "amount": 5000,
    "message": "Have the best honeymoon ever! Love, The Sharmas",
    "isAnonymous": false,
    "paymentMethod": "UPI"
}
```

### Contribution Flow (Technical)

```
┌─────────────────────────────────────────────────────────────────────────┐
│                   CASH FUND CONTRIBUTION FLOW                           │
└─────────────────────────────────────────────────────────────────────────┘

    Guest                Frontend              Gift Service           Payment Service
      │                     │                       │                        │
      │ Enter ₹5000         │                       │                        │
      │ + Message           │                       │                        │
      │────────────────────►│                       │                        │
      │                     │                       │                        │
      │                     │ POST /contribute      │                        │
      │                     │──────────────────────►│                        │
      │                     │                       │                        │
      │                     │                       │ Validate:              │
      │                     │                       │ - Amount >= Min (₹500) │
      │                     │                       │ - Fund is ACTIVE       │
      │                     │                       │                        │
      │                     │                       │ Create contribution    │
      │                     │                       │ (status: PENDING)      │
      │                     │                       │                        │
      │                     │                       │ Initiate payment       │
      │                     │                       │───────────────────────►│
      │                     │                       │                        │
      │                     │                       │◄───────────────────────│
      │                     │◄──────────────────────│ Payment link/order     │
      │◄────────────────────│                       │                        │
      │ Redirect to         │                       │                        │
      │ Razorpay/UPI        │                       │                        │
      │                     │                       │                        │
      │═══════════════════════════════════════════════════════════════════│
      │                    PAYMENT GATEWAY                                 │
      │═══════════════════════════════════════════════════════════════════│
      │                     │                       │                        │
      │ Complete payment    │                       │                        │
      │─────────────────────┼───────────────────────┼───────────────────────►│
      │                     │                       │                        │
      │                     │                       │      Webhook: Success  │
      │                     │                       │◄───────────────────────│
      │                     │                       │                        │
      │                     │                       │ Update contribution    │
      │                     │                       │ status: COMPLETED      │
      │                     │                       │                        │
      │                     │                       │ Update fund.current_   │
      │                     │                       │ amount += ₹5000        │
      │                     │                       │                        │
      │                     │                       │ Publish Kafka event:   │
      │                     │                       │ "fund.contribution"    │
      │                     │                       │                        │
      │                     │◄──────────────────────│ Success response       │
      │◄────────────────────│                       │                        │
      │ 🎉 Thank you!       │                       │                        │
      │                     │                       │                        │
      │                     │                       │        ┌───────────────┤
      │                     │                       │        │ Kafka Consumer│
      │                     │                       │        └───────┬───────┘
      │                     │                       │                │
      │                     │                       │                ▼
      │                     │                       │        Notify Host:
      │                     │                       │        "₹5000 received
      │                     │                       │         for Honeymoon
      │                     │                       │         Fund!"
```

### Key Features of Cash Funds

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    CASH FUND FEATURES                                    │
└─────────────────────────────────────────────────────────────────────────┘

1. FLEXIBLE CONTRIBUTIONS
   ┌─────────────────────────────────────────────────────────────────────┐
   │ • No upper limit - guests can give any amount                       │
   │ • Minimum threshold (configurable, default ₹500)                    │
   │ • Quick amount buttons for convenience                              │
   │ • Custom amount input                                               │
   └─────────────────────────────────────────────────────────────────────┘

2. PROGRESS TRACKING
   ┌─────────────────────────────────────────────────────────────────────┐
   │ • Visual progress bar                                               │
   │ • Percentage complete                                               │
   │ • Milestone celebrations (25%, 50%, 75%, 100%)                      │
   │ • Real-time updates via WebSocket                                   │
   └─────────────────────────────────────────────────────────────────────┘

3. PRIVACY OPTIONS
   ┌─────────────────────────────────────────────────────────────────────┐
   │ Host can configure:                                                 │
   │ • Show/hide contributor names                                       │
   │ • Show/hide contribution amounts                                    │
   │ • Allow anonymous contributions                                     │
   │                                                                     │
   │ Guest can choose:                                                   │
   │ • Contribute anonymously                                            │
   │ • Add a personal message (visible to couple)                        │
   └─────────────────────────────────────────────────────────────────────┘

4. OVERFUNDING
   ┌─────────────────────────────────────────────────────────────────────┐
   │ • Option to allow contributions beyond target                       │
   │ • "Stretch goal" feature                                            │
   │ • Example: Target ₹4L reached, now ₹4.5L for upgraded room!        │
   └─────────────────────────────────────────────────────────────────────┘

5. MULTIPLE FUNDS PER EVENT
   ┌─────────────────────────────────────────────────────────────────────┐
   │ Couples can create multiple funds:                                  │
   │                                                                     │
   │ Event: Sharma-Verma Wedding                                         │
   │ ├── 🏝️ Honeymoon Fund - ₹4,00,000                                  │
   │ ├── 🏠 New Home Fund - ₹10,00,000                                  │
   │ ├── 💑 Date Night Fund - ₹50,000                                   │
   │ └── 🎁 Regular Wishlist (physical items)                           │
   └─────────────────────────────────────────────────────────────────────┘

6. WITHDRAWAL & PAYOUT
   ┌─────────────────────────────────────────────────────────────────────┐
   │ • Host can request withdrawal after event                           │
   │ • Direct bank transfer                                              │
   │ • Platform fee deduction (if applicable)                            │
   │ • Transaction history & receipts                                    │
   └─────────────────────────────────────────────────────────────────────┘
```

### Difference: Physical Items vs Cash Funds

```
┌─────────────────────────────────────────────────────────────────────────┐
│           PHYSICAL WISHLIST ITEMS vs CASH FUNDS                         │
└─────────────────────────────────────────────────────────────────────────┘

    PHYSICAL WISHLIST ITEM                    CASH FUND
    ──────────────────────                    ─────────
    
    🎁 LED TV - ₹50,000                       🏝️ Honeymoon Fund - ₹4,00,000
    ├── Fixed price                           ├── Target amount (flexible)
    ├── Qty: 1 needed                         ├── Any amount contribution
    ├── Can be reserved by ONE guest          ├── MANY guests contribute
    │   OR split (group gifting)              │   any amount they want
    ├── Guest either buys full item           ├── No "reserved" state
    │   or contributes to pool                ├── Always open for more
    ├── Status: Available → Reserved          ├── Status: Active until
    │   → Purchased → Delivered               │   withdrawn
    └── Physical delivery expected            └── Cash payout to couple
    
    USE CASE:                                 USE CASE:
    "We need a TV, anyone can                 "We want to go to Maldives,
    chip in ₹5000-₹10000 towards it"          everyone contribute what
                                               they can afford"
```

---

## 4. Payment System (Razorpay/UPI) - भुगतान प्रणाली

### Why Razorpay for Indian Audience? | Razorpay क्यों?

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    PAYMENT GATEWAY COMPARISON                           │
│                    पेमेंट गेटवे तुलना                                    │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────┬─────────────────┬─────────────────┬─────────────────┐
│   RAZORPAY ✅   │    PAYTM        │   PHONEPE       │    STRIPE       │
│   (Recommended) │                 │                 │                 │
├─────────────────┼─────────────────┼─────────────────┼─────────────────┤
│ UPI: ✅         │ UPI: ✅         │ UPI: ✅         │ UPI: ❌         │
│ Cards: ✅       │ Cards: ✅       │ Cards: Limited  │ Cards: ✅       │
│ NetBanking: ✅  │ NetBanking: ✅  │ NetBanking: ❌  │ NetBanking: ❌  │
│ Wallets: ✅     │ Wallets: ✅     │ Wallets: ✅     │ Wallets: ❌     │
├─────────────────┼─────────────────┼─────────────────┼─────────────────┤
│ Charges: 2%     │ Charges: 1.99%  │ Charges: 0%*    │ Charges: 2.9%   │
│ Setup: Easy     │ Setup: Medium   │ Setup: Hard     │ Setup: Easy     │
│ Docs: Excellent │ Docs: Good      │ Docs: Poor      │ Docs: Excellent │
│ India Focus: ✅ │ India Focus: ✅ │ India Focus: ✅ │ India Focus: ❌ │
└─────────────────┴─────────────────┴─────────────────┴─────────────────┘

    * PhonePe business charges apply for high volume
```

### Payment Methods Supported | समर्थित भुगतान विधियां

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    PAYMENT OPTIONS FOR GUESTS                           │
│                    मेहमानों के लिए भुगतान विकल्प                          │
└─────────────────────────────────────────────────────────────────────────┘

    ┌──────────────────────────────────────────────────────────────────┐
    │  🔹 UPI (Most Popular in India) - सबसे लोकप्रिय                  │
    │     ├── Google Pay (GPay)                                        │
    │     ├── PhonePe                                                  │
    │     ├── Paytm                                                    │
    │     ├── BHIM                                                     │
    │     └── Any UPI App (upi://pay)                                  │
    │                                                                  │
    │  🔹 Cards - कार्ड                                                 │
    │     ├── Debit Cards (Visa, Mastercard, RuPay)                    │
    │     ├── Credit Cards                                             │
    │     └── Prepaid Cards                                            │
    │                                                                  │
    │  🔹 Net Banking - नेट बैंकिंग                                     │
    │     ├── All major Indian banks (SBI, HDFC, ICICI, etc.)          │
    │     └── 50+ banks supported                                      │
    │                                                                  │
    │  🔹 Wallets - वॉलेट                                               │
    │     ├── Paytm Wallet                                             │
    │     ├── Amazon Pay                                               │
    │     └── Mobikwik                                                 │
    │                                                                  │
    │  🔹 EMI (For large contributions) - किस्तों में भुगतान            │
    │     └── Credit Card EMI (3/6/9/12 months)                        │
    └──────────────────────────────────────────────────────────────────┘
```

### Platform Charges & Fee Structure | प्लेटफॉर्म शुल्क

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    FEE STRUCTURE - शुल्क संरचना                         │
└─────────────────────────────────────────────────────────────────────────┘

    WHO PAYS WHAT? - कौन क्या भुगतान करता है?
    ─────────────────────────────────────────

    OPTION 1: Guest Pays All (Recommended) - मेहमान सब भुगतान करे
    ┌────────────────────────────────────────────────────────────────────┐
    │ Guest wants to contribute: ₹5,000                                  │
    │ मेहमान देना चाहता है: ₹5,000                                        │
    │                                                                    │
    │ + Payment Gateway Fee (2%): ₹100                                   │
    │ + Platform Fee (2.5%): ₹125                                        │
    │ ─────────────────────────────                                      │
    │ Guest Pays Total: ₹5,225                                           │
    │ मेहमान कुल भुगतान: ₹5,225                                           │
    │                                                                    │
    │ Couple Receives: ₹5,000 ✅                                         │
    │ जोड़े को मिलता है: ₹5,000 ✅                                        │
    └────────────────────────────────────────────────────────────────────┘

    OPTION 2: Couple Pays (From contributions) - जोड़ा भुगतान करे
    ┌────────────────────────────────────────────────────────────────────┐
    │ Guest contributes: ₹5,000                                          │
    │ मेहमान देता है: ₹5,000                                              │
    │                                                                    │
    │ - Payment Gateway Fee (2%): ₹100                                   │
    │ - Platform Fee (2.5%): ₹125                                        │
    │ ─────────────────────────────                                      │
    │ Couple Receives: ₹4,775                                            │
    │ जोड़े को मिलता है: ₹4,775                                           │
    └────────────────────────────────────────────────────────────────────┘

    OPTION 3: Split Fees - शुल्क बांटना
    ┌────────────────────────────────────────────────────────────────────┐
    │ Platform fee paid by couple                                        │
    │ Gateway fee paid by guest                                          │
    │ (Most balanced approach)                                           │
    └────────────────────────────────────────────────────────────────────┘

    FEE BREAKDOWN - शुल्क विवरण:
    ┌────────────────────────────────────────────────────────────────────┐
    │ Component              │ Fee        │ Who Pays      │ Notes        │
    ├────────────────────────┼────────────┼───────────────┼──────────────┤
    │ Razorpay (UPI)         │ 0%*        │ -             │ Free for UPI │
    │ Razorpay (Cards)       │ 2%         │ Configurable  │ + 18% GST    │
    │ Razorpay (NetBanking)  │ 2%         │ Configurable  │ + 18% GST    │
    │ Platform Fee           │ 2.5%       │ Host/Guest    │ Our revenue  │
    │ GST on Platform Fee    │ 18%        │ Same as above │ Government   │
    └────────────────────────────────────────────────────────────────────┘
    
    * UPI transactions under ₹2000 are free on Razorpay
```

### Payment Flow - Simple Explanation | सरल भुगतान प्रक्रिया

```
┌─────────────────────────────────────────────────────────────────────────┐
│              PAYMENT FLOW - भुगतान प्रवाह (सरल भाषा में)                  │
└─────────────────────────────────────────────────────────────────────────┘

    मेहमान का अनुभव (Guest Experience):
    ────────────────────────────────────

    Step 1: Choose Amount | राशि चुनें
    ┌────────────────────────────────────────────────┐
    │  🎁 Honeymoon Fund में योगदान दें               │
    │                                                │
    │  राशि डालें: ₹ [____5000____]                  │
    │                                                │
    │  Quick: [₹1000] [₹2500] [₹5000] [₹10000]       │
    │                                                │
    │  संदेश (Optional): [शुभकामनाएं! 🎉]            │
    │                                                │
    │  [ ] मेरा नाम गुप्त रखें (Anonymous)            │
    │                                                │
    │         [ आगे बढ़ें → ]                         │
    └────────────────────────────────────────────────┘
                          │
                          ▼
    Step 2: Review Charges | शुल्क देखें
    ┌────────────────────────────────────────────────┐
    │  📋 भुगतान विवरण                                │
    │  ──────────────────────────────                │
    │  आपका योगदान:          ₹5,000                  │
    │  प्लेटफॉर्म शुल्क (2.5%): ₹125                  │
    │  पेमेंट गेटवे (2%):      ₹100                  │
    │  ──────────────────────────────                │
    │  कुल भुगतान:            ₹5,225                  │
    │                                                │
    │  ✓ जोड़े को पूरे ₹5,000 मिलेंगे                 │
    │                                                │
    │         [ भुगतान करें 💳 ]                      │
    └────────────────────────────────────────────────┘
                          │
                          ▼
    Step 3: Choose Payment Method | भुगतान विधि चुनें
    ┌────────────────────────────────────────────────┐
    │  💳 भुगतान विधि चुनें                           │
    │                                                │
    │  ┌──────────────────────────────────────────┐  │
    │  │ 📱 UPI                          (सबसे तेज़) │  │
    │  │    GPay • PhonePe • Paytm • BHIM         │  │
    │  └──────────────────────────────────────────┘  │
    │                                                │
    │  ┌──────────────────────────────────────────┐  │
    │  │ 💳 Debit/Credit Card                     │  │
    │  └──────────────────────────────────────────┘  │
    │                                                │
    │  ┌──────────────────────────────────────────┐  │
    │  │ 🏦 Net Banking                           │  │
    │  └──────────────────────────────────────────┘  │
    │                                                │
    │  ┌──────────────────────────────────────────┐  │
    │  │ 👛 Wallet (Paytm/Amazon Pay)             │  │
    │  └──────────────────────────────────────────┘  │
    └────────────────────────────────────────────────┘
                          │
                          ▼
    Step 4: Complete Payment | भुगतान पूरा करें
    ┌────────────────────────────────────────────────┐
    │           RAZORPAY PAYMENT PAGE                │
    │      (Redirects to bank/UPI app)              │
    └────────────────────────────────────────────────┘
                          │
                          ▼
    Step 5: Success! | सफल!
    ┌────────────────────────────────────────────────┐
    │          🎉 भुगतान सफल! 🎉                      │
    │                                                │
    │  आपका योगदान: ₹5,000                           │
    │  Transaction ID: pay_xyz123                    │
    │                                                │
    │  Rahul & Priya को आपके योगदान की सूचना         │
    │  भेज दी गई है।                                  │
    │                                                │
    │  📧 रसीद आपके email पर भेजी गई है               │
    │                                                │
    │         [ 🏠 Home पर जाएं ]                     │
    └────────────────────────────────────────────────┘
```

### Technical Payment Integration | तकनीकी एकीकरण

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    RAZORPAY INTEGRATION FLOW                            │
└─────────────────────────────────────────────────────────────────────────┘

    Frontend              Backend                Razorpay            Bank/UPI
        │                    │                      │                    │
        │ 1. Initiate Pay    │                      │                    │
        │───────────────────►│                      │                    │
        │                    │                      │                    │
        │                    │ 2. Create Order      │                    │
        │                    │─────────────────────►│                    │
        │                    │                      │                    │
        │                    │◄─────────────────────│                    │
        │                    │   order_id           │                    │
        │                    │                      │                    │
        │◄───────────────────│                      │                    │
        │ 3. Order Details   │                      │                    │
        │                    │                      │                    │
        │ 4. Open Razorpay   │                      │                    │
        │   Checkout Modal   │                      │                    │
        │──────────────────────────────────────────►│                    │
        │                    │                      │                    │
        │                    │                      │ 5. Redirect to     │
        │                    │                      │    Bank/UPI        │
        │                    │                      │───────────────────►│
        │                    │                      │                    │
        │                    │                      │◄───────────────────│
        │                    │                      │   Payment Done     │
        │                    │                      │                    │
        │◄──────────────────────────────────────────│                    │
        │ 6. Payment Response│                      │                    │
        │   (razorpay_payment_id)                   │                    │
        │                    │                      │                    │
        │ 7. Verify Payment  │                      │                    │
        │───────────────────►│                      │                    │
        │                    │                      │                    │
        │                    │ 8. Verify Signature  │                    │
        │                    │─────────────────────►│                    │
        │                    │                      │                    │
        │                    │◄─────────────────────│                    │
        │                    │   Verified ✓         │                    │
        │                    │                      │                    │
        │                    │ 9. Update DB         │                    │
        │                    │   (Contribution)     │                    │
        │                    │                      │                    │
        │◄───────────────────│                      │                    │
        │ 10. Success!       │                      │                    │
```

### Database Schema for Payments | भुगतान डेटाबेस

```sql
-- Payment Orders (Created before payment)
CREATE TABLE payment_orders (
    id                    UUID PRIMARY KEY,
    razorpay_order_id     VARCHAR(50) UNIQUE,     -- order_xyz123
    
    -- What is being paid for
    entity_type           VARCHAR(20) NOT NULL,   -- FUND_CONTRIBUTION, GIFT_CONTRIBUTION
    entity_id             UUID NOT NULL,          -- fund_id or wishlist_item_id
    
    -- Amounts (in paise for Razorpay)
    base_amount           DECIMAL(10,2) NOT NULL, -- ₹5,000
    platform_fee          DECIMAL(10,2),          -- ₹125
    gateway_fee           DECIMAL(10,2),          -- ₹100
    gst_amount            DECIMAL(10,2),          -- GST on fees
    total_amount          DECIMAL(10,2) NOT NULL, -- ₹5,225
    currency              VARCHAR(3) DEFAULT 'INR',
    
    -- User info
    guest_id              UUID REFERENCES users(id),
    guest_email           VARCHAR(255),
    guest_phone           VARCHAR(20),
    
    -- Status
    status                VARCHAR(20) DEFAULT 'CREATED',  -- CREATED, PAID, FAILED, EXPIRED
    
    -- Timestamps
    created_at            TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at            TIMESTAMP,              -- Orders expire in 30 mins
    paid_at               TIMESTAMP
);

-- Payment Transactions (After payment attempt)
CREATE TABLE payment_transactions (
    id                    UUID PRIMARY KEY,
    order_id              UUID REFERENCES payment_orders(id),
    
    -- Razorpay details
    razorpay_payment_id   VARCHAR(50),            -- pay_xyz123
    razorpay_signature    VARCHAR(100),
    
    -- Payment details
    payment_method        VARCHAR(30),            -- upi, card, netbanking, wallet
    bank_name             VARCHAR(50),            -- HDFC, SBI, etc.
    wallet_name           VARCHAR(50),            -- paytm, amazonpay
    upi_vpa               VARCHAR(100),           -- user@upi
    card_last4            VARCHAR(4),             -- Last 4 digits
    card_network          VARCHAR(20),            -- visa, mastercard, rupay
    
    -- Status
    status                VARCHAR(20),            -- SUCCESS, FAILED, PENDING
    error_code            VARCHAR(50),
    error_description     TEXT,
    
    -- Timestamps
    attempted_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at          TIMESTAMP
);

-- Refunds
CREATE TABLE refunds (
    id                    UUID PRIMARY KEY,
    transaction_id        UUID REFERENCES payment_transactions(id),
    razorpay_refund_id    VARCHAR(50),
    
    amount                DECIMAL(10,2) NOT NULL,
    reason                TEXT,
    status                VARCHAR(20),            -- PENDING, PROCESSED, FAILED
    
    initiated_by          UUID REFERENCES users(id),
    initiated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_at          TIMESTAMP
);

-- Payouts (To couples)
CREATE TABLE payouts (
    id                    UUID PRIMARY KEY,
    event_id              UUID REFERENCES events(id),
    host_id               UUID REFERENCES users(id),
    
    -- Bank details (encrypted)
    bank_account_number   VARCHAR(255),           -- Encrypted
    bank_ifsc             VARCHAR(20),
    bank_name             VARCHAR(100),
    account_holder_name   VARCHAR(100),
    
    -- Amount
    total_contributions   DECIMAL(12,2),
    platform_fees         DECIMAL(10,2),
    payout_amount         DECIMAL(12,2),
    
    -- Status
    status                VARCHAR(20),            -- REQUESTED, PROCESSING, COMPLETED, FAILED
    razorpay_payout_id    VARCHAR(50),
    utr_number            VARCHAR(50),            -- Bank transfer reference
    
    -- Timestamps
    requested_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_at          TIMESTAMP
);
```

### Refund Scenarios | रिफंड परिदृश्य

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    REFUND SCENARIOS - रिफंड के मामले                    │
└─────────────────────────────────────────────────────────────────────────┘

    WHEN REFUNDS HAPPEN - कब रिफंड होता है:
    ────────────────────────────────────────

    1. Event Cancelled - इवेंट रद्द
    ┌────────────────────────────────────────────────────────────────────┐
    │ Scenario: Couple cancels the wedding                               │
    │ परिदृश्य: शादी रद्द हो गई                                           │
    │                                                                    │
    │ Action: Full refund to all contributors                            │
    │ कार्रवाई: सभी योगदानकर्ताओं को पूरा रिफंड                            │
    │                                                                    │
    │ Timeline: 5-7 business days                                        │
    │ समय: 5-7 कार्य दिवस                                                 │
    └────────────────────────────────────────────────────────────────────┘

    2. Duplicate Payment - दोहरा भुगतान
    ┌────────────────────────────────────────────────────────────────────┐
    │ Scenario: Guest accidentally paid twice                            │
    │ परिदृश्य: मेहमान ने गलती से दो बार भुगतान कर दिया                   │
    │                                                                    │
    │ Action: Refund duplicate amount                                    │
    │ कार्रवाई: दूसरी राशि वापस                                           │
    │                                                                    │
    │ Timeline: 3-5 business days                                        │
    └────────────────────────────────────────────────────────────────────┘

    3. Payment Error - भुगतान त्रुटि
    ┌────────────────────────────────────────────────────────────────────┐
    │ Scenario: Money debited but payment failed                         │
    │ परिदृश्य: पैसे कटे पर payment fail दिखा                            │
    │                                                                    │
    │ Action: Auto-refund by Razorpay (usually within 24 hrs)           │
    │ कार्रवाई: Razorpay द्वारा स्वतः रिफंड (आमतौर पर 24 घंटे में)        │
    └────────────────────────────────────────────────────────────────────┘

    4. Guest Request - मेहमान का अनुरोध
    ┌────────────────────────────────────────────────────────────────────┐
    │ Scenario: Guest wants money back before event                      │
    │ परिदृश्य: मेहमान को इवेंट से पहले पैसे वापस चाहिए                   │
    │                                                                    │
    │ Policy: Subject to host approval                                   │
    │ नीति: होस्ट की मंजूरी पर निर्भर                                     │
    │                                                                    │
    │ Note: Platform fee may not be refundable                          │
    └────────────────────────────────────────────────────────────────────┘

    REFUND FLOW - रिफंड प्रक्रिया:
    ───────────────────────────────

    Request → Review → Approve → Process → Complete
       │         │        │         │          │
       │         │        │         │          └── Credited to source
       │         │        │         │              (original payment method)
       │         │        │         │
       │         │        │         └── Razorpay processes refund
       │         │        │
       │         │        └── Admin/Host approves
       │         │
       │         └── Support team reviews
       │
       └── Guest/System initiates
```

### Payout to Couples | जोड़े को भुगतान

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    PAYOUT FLOW - जोड़े को राशि मिलना                     │
└─────────────────────────────────────────────────────────────────────────┘

    कब मिलता है पैसा? When do couples get money?
    ─────────────────────────────────────────────

    OPTION 1: After Event (Recommended) - इवेंट के बाद
    ┌────────────────────────────────────────────────────────────────────┐
    │ • सारे योगदान इकट्ठे होने दें                                        │
    │ • इवेंट के 3-5 दिन बाद withdrawal request करें                     │
    │ • 3-5 कार्य दिवसों में बैंक में जमा                                  │
    │                                                                    │
    │ Benefits:                                                          │
    │ • एक बार में सारा पैसा मिलता है                                      │
    │ • कम transaction fees                                              │
    │ • आसान tracking                                                    │
    └────────────────────────────────────────────────────────────────────┘

    OPTION 2: Instant Settlement - तुरंत निपटान
    ┌────────────────────────────────────────────────────────────────────┐
    │ • Razorpay Route (higher fee)                                      │
    │ • हर contribution के 24 घंटे में बैंक में                            │
    │ • Additional 0.25% fee                                             │
    │                                                                    │
    │ Use when: Urgent need for funds                                    │
    └────────────────────────────────────────────────────────────────────┘

    PAYOUT SUMMARY EXAMPLE - उदाहरण:
    ─────────────────────────────────

    ┌────────────────────────────────────────────────────────────────────┐
    │                    📊 PAYOUT SUMMARY                                │
    │                    भुगतान सारांश                                    │
    │ ────────────────────────────────────────────────────────────────── │
    │                                                                    │
    │ Total Contributions Received:              ₹4,25,000               │
    │ कुल योगदान प्राप्त:                                                 │
    │                                                                    │
    │ Number of Contributors: 47                                         │
    │ योगदानकर्ताओं की संख्या: 47                                         │
    │                                                                    │
    │ ─────────────────────────────────────────────────────────────────  │
    │ DEDUCTIONS - कटौती:                                                │
    │                                                                    │
    │ Platform Fee (2.5%):                       - ₹10,625               │
    │ प्लेटफॉर्म शुल्क:                                                    │
    │                                                                    │
    │ GST on Platform Fee (18%):                 - ₹1,912                │
    │ GST:                                                               │
    │                                                                    │
    │ (Gateway fees already deducted at contribution time)               │
    │ ─────────────────────────────────────────────────────────────────  │
    │                                                                    │
    │ FINAL PAYOUT AMOUNT:                       ₹4,12,463              │
    │ अंतिम भुगतान राशि:                          ₹4,12,463              │
    │                                                                    │
    │ Transfer to: HDFC Bank ****4521                                    │
    │ Expected by: 22 Nov 2026                                           │
    │                                                                    │
    │              [ 🏦 Request Payout ]                                 │
    └────────────────────────────────────────────────────────────────────┘
```

---

## 5. Observability & Monitoring - निगरानी प्रणाली

### Why Observability Matters | निगरानी क्यों जरूरी है?

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    THE THREE PILLARS OF OBSERVABILITY                   │
│                    निगरानी के तीन स्तंभ                                  │
└─────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
    │     LOGS        │    │    METRICS      │    │    TRACES       │
    │     लॉग्स       │    │    मेट्रिक्स     │    │    ट्रेसेस      │
    ├─────────────────┤    ├─────────────────┤    ├─────────────────┤
    │ "What happened" │    │"How much/many"  │    │ "Request path"  │
    │ "क्या हुआ"       │    │"कितना"          │    │"अनुरोध का पथ"   │
    ├─────────────────┤    ├─────────────────┤    ├─────────────────┤
    │ • Error details │    │ • CPU usage     │    │ • API latency   │
    │ • Stack traces  │    │ • Memory        │    │ • Service calls │
    │ • User actions  │    │ • Request count │    │ • DB queries    │
    │ • Audit trail   │    │ • Response time │    │ • External APIs │
    ├─────────────────┤    ├─────────────────┤    ├─────────────────┤
    │ Tool: ELK Stack │    │Tool: Prometheus │    │ Tool: Jaeger    │
    │   or Loki       │    │   + Grafana     │    │  or Zipkin      │
    └─────────────────┘    └─────────────────┘    └─────────────────┘
```

### Observability Stack | निगरानी टूल्स

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    OBSERVABILITY ARCHITECTURE                           │
└─────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────────────────────┐
    │                      MICROSERVICES                                  │
    │  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐           │
    │  │ User     │  │ Event    │  │ Gift     │  │ Payment  │           │
    │  │ Service  │  │ Service  │  │ Service  │  │ Service  │           │
    │  └────┬─────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘           │
    │       │             │             │             │                  │
    │       └─────────────┴──────┬──────┴─────────────┘                  │
    │                            │                                       │
    │                   (Logs, Metrics, Traces)                          │
    │                            │                                       │
    └────────────────────────────┼───────────────────────────────────────┘
                                 │
                                 ▼
    ┌────────────────────────────────────────────────────────────────────┐
    │                    OBSERVABILITY LAYER                             │
    │                                                                    │
    │  ┌──────────────────────────────────────────────────────────────┐ │
    │  │                 OpenTelemetry Collector                      │ │
    │  │         (Collects logs, metrics, traces from all services)   │ │
    │  └─────────────────────────┬────────────────────────────────────┘ │
    │                            │                                      │
    │            ┌───────────────┼───────────────┐                      │
    │            │               │               │                      │
    │            ▼               ▼               ▼                      │
    │     ┌───────────┐   ┌───────────┐   ┌───────────┐                │
    │     │   Loki    │   │Prometheus │   │   Tempo   │                │
    │     │  (Logs)   │   │ (Metrics) │   │ (Traces)  │                │
    │     └─────┬─────┘   └─────┬─────┘   └─────┬─────┘                │
    │           │               │               │                      │
    │           └───────────────┼───────────────┘                      │
    │                           │                                      │
    │                           ▼                                      │
    │                    ┌───────────┐                                 │
    │                    │  GRAFANA  │ ◄── Dashboards & Alerts         │
    │                    └───────────┘                                 │
    │                                                                    │
    └────────────────────────────────────────────────────────────────────┘
```

### Key Metrics to Monitor | मुख्य मेट्रिक्स

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    CRITICAL METRICS - महत्वपूर्ण मेट्रिक्स               │
└─────────────────────────────────────────────────────────────────────────┘

    1. BUSINESS METRICS - व्यापार मेट्रिक्स
    ┌────────────────────────────────────────────────────────────────────┐
    │ Metric                          │ Alert Threshold                 │
    ├─────────────────────────────────┼─────────────────────────────────┤
    │ payment_success_rate            │ < 95% → CRITICAL                │
    │ भुगतान सफलता दर                  │                                 │
    │                                 │                                 │
    │ contributions_per_hour          │ Anomaly detection               │
    │ प्रति घंटा योगदान                │                                 │
    │                                 │                                 │
    │ active_events_count             │ Monitor trend                   │
    │ सक्रिय इवेंट्स                   │                                 │
    │                                 │                                 │
    │ avg_contribution_amount         │ < ₹500 → Warning                │
    │ औसत योगदान राशि                 │                                 │
    └────────────────────────────────────────────────────────────────────┘

    2. TECHNICAL METRICS - तकनीकी मेट्रिक्स
    ┌────────────────────────────────────────────────────────────────────┐
    │ Metric                          │ Alert Threshold                 │
    ├─────────────────────────────────┼─────────────────────────────────┤
    │ api_response_time_p99           │ > 500ms → Warning               │
    │ API प्रतिक्रिया समय              │ > 2s → CRITICAL                 │
    │                                 │                                 │
    │ error_rate_5xx                  │ > 1% → CRITICAL                 │
    │ सर्वर त्रुटि दर                  │                                 │
    │                                 │                                 │
    │ database_connection_pool        │ > 80% utilized → Warning        │
    │ डेटाबेस कनेक्शन                  │                                 │
    │                                 │                                 │
    │ kafka_consumer_lag              │ > 10000 → Warning               │
    │ Kafka संदेश विलंब                │                                 │
    │                                 │                                 │
    │ cpu_usage                       │ > 80% → Warning                 │
    │ CPU उपयोग                       │                                 │
    │                                 │                                 │
    │ memory_usage                    │ > 85% → Warning                 │
    │ मेमोरी उपयोग                     │                                 │
    └────────────────────────────────────────────────────────────────────┘

    3. PAYMENT-SPECIFIC METRICS - भुगतान मेट्रिक्स
    ┌────────────────────────────────────────────────────────────────────┐
    │ Metric                          │ Alert Threshold                 │
    ├─────────────────────────────────┼─────────────────────────────────┤
    │ razorpay_api_latency            │ > 5s → Warning                  │
    │                                 │                                 │
    │ payment_failures_by_reason      │ Monitor patterns                │
    │ (card_declined, insufficient_   │                                 │
    │ funds, bank_timeout)            │                                 │
    │                                 │                                 │
    │ refund_pending_count            │ > 50 → Warning                  │
    │ पेंडिंग रिफंड                    │                                 │
    │                                 │                                 │
    │ payout_failures                 │ Any failure → Alert             │
    │ भुगतान विफलता                    │                                 │
    └────────────────────────────────────────────────────────────────────┘
```

### Logging Strategy | लॉगिंग रणनीति

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    STRUCTURED LOGGING - संरचित लॉगिंग                   │
└─────────────────────────────────────────────────────────────────────────┘

    LOG LEVELS - लॉग स्तर:
    ────────────────────────

    ┌─────────┬──────────────────────────────────────────────────────────┐
    │  LEVEL  │  WHEN TO USE                                            │
    ├─────────┼──────────────────────────────────────────────────────────┤
    │  ERROR  │  Payment failed, Database connection lost               │
    │         │  भुगतान विफल, डेटाबेस कनेक्शन टूटा                        │
    ├─────────┼──────────────────────────────────────────────────────────┤
    │  WARN   │  Slow query, Retry attempted, Rate limit approached     │
    │         │  धीमी क्वेरी, पुनः प्रयास, दर सीमा पास                     │
    ├─────────┼──────────────────────────────────────────────────────────┤
    │  INFO   │  Payment successful, User logged in, Event created      │
    │         │  भुगतान सफल, उपयोगकर्ता लॉगिन, इवेंट बनाया                │
    ├─────────┼──────────────────────────────────────────────────────────┤
    │  DEBUG  │  Request details, SQL queries (dev only)                │
    │         │  अनुरोध विवरण, SQL क्वेरीज                                │
    └─────────┴──────────────────────────────────────────────────────────┘

    EXAMPLE LOG ENTRIES:
    ────────────────────

    // Payment Success Log
    {
      "timestamp": "2026-11-17T12:30:45.123Z",
      "level": "INFO",
      "service": "payment-service",
      "traceId": "abc123xyz",
      "spanId": "span456",
      "event": "PAYMENT_SUCCESS",
      "data": {
        "orderId": "order_xyz",
        "razorpayPaymentId": "pay_abc123",
        "amount": 5000,
        "method": "upi",
        "fundId": "fund_123",
        "guestId": "user_456"
      }
    }

    // Payment Failure Log
    {
      "timestamp": "2026-11-17T12:31:00.456Z",
      "level": "ERROR",
      "service": "payment-service",
      "traceId": "def456abc",
      "event": "PAYMENT_FAILED",
      "error": {
        "code": "BANK_DECLINED",
        "message": "Transaction declined by bank",
        "razorpayErrorCode": "BAD_REQUEST_ERROR"
      },
      "data": {
        "orderId": "order_xyz2",
        "amount": 10000,
        "method": "card",
        "cardNetwork": "visa"
      }
    }
```

### Alerting Rules | अलर्ट नियम

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    ALERTING CONFIGURATION - अलर्ट सेटअप                  │
└─────────────────────────────────────────────────────────────────────────┘

    SEVERITY LEVELS - गंभीरता स्तर:
    ────────────────────────────────

    🔴 P0 - CRITICAL (तुरंत कार्रवाई)
    ┌────────────────────────────────────────────────────────────────────┐
    │ • Payment service down                                             │
    │ • Database unreachable                                             │
    │ • Payment success rate < 80%                                       │
    │ • All APIs returning 5xx                                           │
    │                                                                    │
    │ Action: Page on-call engineer immediately                          │
    │ Channel: PagerDuty + Phone call + Slack #incidents                 │
    └────────────────────────────────────────────────────────────────────┘

    🟠 P1 - HIGH (1 घंटे में कार्रवाई)
    ┌────────────────────────────────────────────────────────────────────┐
    │ • API latency > 2 seconds                                          │
    │ • Error rate > 5%                                                  │
    │ • Kafka lag > 50000 messages                                       │
    │ • Memory > 90%                                                     │
    │                                                                    │
    │ Action: Investigate within 1 hour                                  │
    │ Channel: Slack #alerts + Email                                     │
    └────────────────────────────────────────────────────────────────────┘

    🟡 P2 - MEDIUM (24 घंटे में कार्रवाई)
    ┌────────────────────────────────────────────────────────────────────┐
    │ • Slow database queries                                            │
    │ • Higher than normal error rate                                    │
    │ • SSL certificate expiring in 14 days                              │
    │                                                                    │
    │ Action: Fix in next business day                                   │
    │ Channel: Slack #monitoring + Email                                 │
    └────────────────────────────────────────────────────────────────────┘

    🟢 P3 - LOW (1 सप्ताह में कार्रवाई)
    ┌────────────────────────────────────────────────────────────────────┐
    │ • Disk usage > 70%                                                 │
    │ • Deprecated API still in use                                      │
    │ • Minor performance degradation                                    │
    │                                                                    │
    │ Action: Add to backlog                                             │
    │ Channel: Weekly report                                             │
    └────────────────────────────────────────────────────────────────────┘
```

### Grafana Dashboard Layout | ग्राफाना डैशबोर्ड

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    GIFTWISH MONITORING DASHBOARD                        │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │ 📊 SYSTEM HEALTH                               Last 24 hours     │   │
│  ├─────────────┬─────────────┬─────────────┬─────────────┐         │   │
│  │ API Success │ Avg Latency │ Active Users│ Error Rate  │         │   │
│  │   99.2% ✅  │   145ms ✅  │    1,234    │   0.3% ✅   │         │   │
│  └─────────────┴─────────────┴─────────────┴─────────────┘         │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
│  ┌───────────────────────────────┐ ┌───────────────────────────────┐   │
│  │ 💳 PAYMENT METRICS            │ │ 📈 BUSINESS METRICS           │   │
│  │                               │ │                               │   │
│  │ Success Rate: 96.5%          │ │ Today's Contributions: ₹2.3L  │   │
│  │ ████████████████░░ 96.5%     │ │ Active Events: 156            │   │
│  │                               │ │ New Users: 89                 │   │
│  │ Failures by Reason:          │ │                               │   │
│  │ • Bank Declined: 45          │ │ Top Fund:                     │   │
│  │ • Timeout: 12                │ │ "Sharma Wedding" ₹3.2L        │   │
│  │ • Insufficient: 8            │ │                               │   │
│  └───────────────────────────────┘ └───────────────────────────────┘   │
│                                                                         │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │ 📉 REQUEST LATENCY (p50, p95, p99)                              │   │
│  │                                                                  │   │
│  │  ms                                                              │   │
│  │  500│                                              ╭─╮           │   │
│  │     │                                           ╭──╯ │           │   │
│  │  300│    ╭──╮                    ╭──╮          │     │           │   │
│  │     │ ╭──╯  ╰──╮  ╭──────────╮ ╭╯  ╰──────────╯     │           │   │
│  │  100│─╯        ╰──╯          ╰─╯                    ╰──         │   │
│  │     └──────────────────────────────────────────────────────     │   │
│  │      00:00    04:00    08:00    12:00    16:00    20:00         │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
│  ┌───────────────────────────────┐ ┌───────────────────────────────┐   │
│  │ 🖥️ SERVICE HEALTH             │ │ 🔔 RECENT ALERTS              │   │
│  │                               │ │                               │   │
│  │ ✅ user-service      UP      │ │ 🟡 12:30 - High latency on    │   │
│  │ ✅ event-service     UP      │ │    payment service (resolved) │   │
│  │ ✅ gift-service      UP      │ │                               │   │
│  │ ✅ payment-service   UP      │ │ 🟢 10:15 - Kafka lag spike    │   │
│  │ ✅ notification-svc  UP      │ │    (auto-recovered)           │   │
│  │ ✅ api-gateway       UP      │ │                               │   │
│  └───────────────────────────────┘ └───────────────────────────────┘   │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 6. Failure Points & Resilience - विफलता बिंदु

### What Can Fail? | क्या विफल हो सकता है?

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    FAILURE POINTS MAP - विफलता बिंदु मानचित्र           │
└─────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────────────────────┐
    │                         USER REQUEST FLOW                           │
    │                                                                     │
    │   User ──►[1]──► API Gateway ──►[2]──► Service ──►[3]──► Database  │
    │                       │                   │                         │
    │                      [4]                 [5]                        │
    │                       │                   │                         │
    │                       ▼                   ▼                         │
    │                   Razorpay             Kafka                        │
    │                      │                   │                          │
    │                     [6]                 [7]                         │
    │                      │                   │                          │
    │                      ▼                   ▼                          │
    │                    Bank            Notification                     │
    │                                     Service                         │
    └─────────────────────────────────────────────────────────────────────┘

    FAILURE POINTS:
    ────────────────

    [1] NETWORK/CDN FAILURE - नेटवर्क विफलता
    [2] SERVICE CRASH - सेवा क्रैश
    [3] DATABASE DOWN - डेटाबेस बंद
    [4] RAZORPAY TIMEOUT - भुगतान गेटवे टाइमआउट
    [5] KAFKA BROKER DOWN - संदेश कतार बंद
    [6] BANK TIMEOUT - बैंक टाइमआउट
    [7] EMAIL/SMS FAILURE - ईमेल/SMS विफल
```

### Detailed Failure Scenarios & Solutions | विस्तृत विफलता परिदृश्य

```
┌─────────────────────────────────────────────────────────────────────────┐
│ FAILURE 1: DATABASE CONNECTION LOST                                     │
│ विफलता 1: डेटाबेस कनेक्शन टूट गया                                         │
└─────────────────────────────────────────────────────────────────────────┘

    SCENARIO - परिदृश्य:
    NeonDB connection pool exhausted or network issue
    डेटाबेस से कनेक्शन टूट गया

    IMPACT - प्रभाव:
    • All services fail to read/write data
    • Users see "Something went wrong" error
    • New contributions cannot be saved

    SOLUTION - समाधान:
    ┌────────────────────────────────────────────────────────────────────┐
    │ 1. Connection Pool Configuration:                                  │
    │    • Min connections: 5                                            │
    │    • Max connections: 20                                           │
    │    • Connection timeout: 30s                                       │
    │    • Idle timeout: 10 mins                                         │
    │                                                                    │
    │ 2. Circuit Breaker (Resilience4j):                                 │
    │    @CircuitBreaker(name = "database", fallbackMethod = "fallback") │
    │    public Data getData() { ... }                                   │
    │                                                                    │
    │ 3. Read Replica for read-heavy operations                          │
    │                                                                    │
    │ 4. Graceful degradation: Show cached data when DB is down          │
    └────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ FAILURE 2: PAYMENT GATEWAY TIMEOUT                                      │
│ विफलता 2: भुगतान गेटवे टाइमआउट                                           │
└─────────────────────────────────────────────────────────────────────────┘

    SCENARIO - परिदृश्य:
    Razorpay API taking too long or returning errors
    Razorpay जवाब नहीं दे रहा

    IMPACT - प्रभाव:
    • Users stuck on payment page
    • Money may be debited but status unknown
    • Frustration and duplicate payment attempts

    SOLUTION - समाधान:
    ┌────────────────────────────────────────────────────────────────────┐
    │ 1. Timeout Configuration:                                          │
    │    • API timeout: 30 seconds                                       │
    │    • Total transaction timeout: 10 minutes                         │
    │                                                                    │
    │ 2. Idempotency:                                                    │
    │    • Use unique order_id for each payment                          │
    │    • Prevent duplicate charges                                     │
    │                                                                    │
    │ 3. Webhook Handling:                                               │
    │    • Don't rely only on callback                                   │
    │    • Listen to Razorpay webhooks                                   │
    │    • payment.captured, payment.failed events                       │
    │                                                                    │
    │ 4. Payment Reconciliation Job:                                     │
    │    • Run every 5 minutes                                           │
    │    • Check pending payments with Razorpay API                      │
    │    • Update status based on actual payment state                   │
    │                                                                    │
    │ 5. User Communication:                                             │
    │    • "Payment processing, please wait..."                          │
    │    • "Don't refresh or go back"                                    │
    │    • Auto-redirect after timeout with clear message                │
    └────────────────────────────────────────────────────────────────────┘

    PAYMENT STATUS RECONCILIATION - भुगतान स्थिति मिलान:
    ┌────────────────────────────────────────────────────────────────────┐
    │                                                                    │
    │  User Clicks Pay → Order Created → Redirect to Razorpay            │
    │        │                │                    │                     │
    │        │                │                    ▼                     │
    │        │                │            [Payment Attempt]             │
    │        │                │                    │                     │
    │        │                │        ┌──────────┴──────────┐          │
    │        │                │        │                     │          │
    │        │                │     Success              Timeout/Error   │
    │        │                │        │                     │          │
    │        │                │        ▼                     ▼          │
    │        │                │   Webhook Received     Webhook Maybe     │
    │        │                │        │                     │          │
    │        │                │        ▼                     ▼          │
    │        │                │   Update Status      Reconciliation Job  │
    │        │                │                      Checks Razorpay API │
    │        │                │                            │            │
    │        │                │                ┌───────────┴───────────┐│
    │        │                │                │                       ││
    │        │                │          Actually Paid          Not Paid│
    │        │                │                │                       ││
    │        │                │                ▼                       ▼│
    │        │                │          Mark Success          Mark Failed
    │        │                │          + Notify User        + Notify User
    │                                                                    │
    └────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ FAILURE 3: DOUBLE PAYMENT (User's money debited twice)                  │
│ विफलता 3: दोहरा भुगतान (पैसे दो बार कट गए)                               │
└─────────────────────────────────────────────────────────────────────────┘

    SCENARIO - परिदृश्य:
    User clicks pay, page hangs, user clicks again
    उपयोगकर्ता ने दोबारा क्लिक कर दिया

    PREVENTION - रोकथाम:
    ┌────────────────────────────────────────────────────────────────────┐
    │ 1. Disable button after click:                                     │
    │    <button (click)="pay()" [disabled]="isProcessing">              │
    │                                                                    │
    │ 2. Idempotency Key:                                                │
    │    • Generate unique key per payment attempt                       │
    │    • Store in Redis with 10-minute TTL                             │
    │    • Reject duplicate requests                                     │
    │                                                                    │
    │ 3. Razorpay Order ID:                                              │
    │    • One order = one payment                                       │
    │    • Cannot pay same order twice                                   │
    │                                                                    │
    │ 4. Frontend state management:                                      │
    │    • Show "Processing..." overlay                                  │
    │    • Block back button                                             │
    │    • Warn on page close attempt                                    │
    └────────────────────────────────────────────────────────────────────┘

    IF DOUBLE PAYMENT HAPPENS - अगर दोहरा भुगतान हो जाए:
    ┌────────────────────────────────────────────────────────────────────┐
    │ 1. Automatic Detection:                                            │
    │    • Compare payment amount + user + fund within 5 minutes         │
    │    • Flag as potential duplicate                                   │
    │                                                                    │
    │ 2. Automatic Refund:                                               │
    │    • If confirmed duplicate, auto-initiate refund                  │
    │    • Notify user: "Duplicate payment detected, refund initiated"   │
    │                                                                    │
    │ 3. Manual Review Queue:                                            │
    │    • Suspicious transactions flagged for admin review              │
    └────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ FAILURE 4: KAFKA DOWN (Notifications not sent)                          │
│ विफलता 4: Kafka बंद (सूचनाएं नहीं भेजी गईं)                              │
└─────────────────────────────────────────────────────────────────────────┘

    SCENARIO - परिदृश्य:
    Kafka broker unreachable, messages not published
    संदेश publish नहीं हो रहे

    IMPACT - प्रभाव:
    • Hosts don't receive contribution notifications
    • Guests don't receive confirmation emails
    • Analytics events lost

    SOLUTION - समाधान:
    ┌────────────────────────────────────────────────────────────────────┐
    │ 1. Local Fallback Queue:                                           │
    │    • If Kafka fails, save to local database table                  │
    │    • Background job retries publishing                             │
    │                                                                    │
    │ 2. Dead Letter Queue (DLQ):                                        │
    │    • Failed messages go to DLQ                                     │
    │    • Manual/automated retry from DLQ                               │
    │                                                                    │
    │ 3. Critical vs Non-Critical:                                       │
    │    • Payment confirmation: MUST send (retry aggressively)          │
    │    • Analytics: Can delay (batch later)                            │
    │                                                                    │
    │ 4. Direct Email Fallback:                                          │
    │    • For critical notifications                                    │
    │    • Bypass Kafka, call email service directly                     │
    └────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ FAILURE 5: SERVICE CRASH DURING PAYMENT                                 │
│ विफलता 5: भुगतान के दौरान सेवा क्रैश                                      │
└─────────────────────────────────────────────────────────────────────────┘

    SCENARIO - परिदृश्य:
    Payment service crashes after Razorpay confirms but before DB update
    Razorpay ने पैसे ले लिए पर हमारे DB में update नहीं हुआ

    THIS IS THE WORST SCENARIO! यह सबसे खराब स्थिति है!

    SOLUTION - समाधान:
    ┌────────────────────────────────────────────────────────────────────┐
    │                    SAGA PATTERN                                    │
    │                                                                    │
    │ Instead of:                                                        │
    │ 1. Charge user                                                     │
    │ 2. Update database  ← Crash here = lost transaction               │
    │                                                                    │
    │ Use:                                                               │
    │ 1. Create order (status: CREATED)                                  │
    │ 2. Charge user via Razorpay                                        │
    │ 3. Razorpay sends webhook (payment.captured)                       │
    │ 4. Webhook handler updates order (status: PAID)                    │
    │ 5. If webhook missed, reconciliation job catches it                │
    │                                                                    │
    │ KEY PRINCIPLE:                                                     │
    │ Never trust only the synchronous response.                         │
    │ Always have webhook + reconciliation as backup.                    │
    └────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ FAILURE 6: USER CLOSES BROWSER DURING PAYMENT                           │
│ विफलता 6: उपयोगकर्ता ने भुगतान के दौरान ब्राउज़र बंद कर दिया              │
└─────────────────────────────────────────────────────────────────────────┘

    SCENARIO - परिदृश्य:
    User closed browser after bank page, before returning to our site
    उपयोगकर्ता बैंक पेज के बाद वापस नहीं आया

    SOLUTION - समाधान:
    ┌────────────────────────────────────────────────────────────────────┐
    │ 1. Razorpay Webhook:                                               │
    │    • We still receive payment.captured event                       │
    │    • Update our database from webhook                              │
    │                                                                    │
    │ 2. "Pending Payment" Banner:                                       │
    │    • When user returns, show status of pending orders              │
    │    • "Your payment of ₹5000 was successful!"                       │
    │                                                                    │
    │ 3. Email Confirmation:                                             │
    │    • Send email regardless of browser state                        │
    │    • User knows payment went through                               │
    └────────────────────────────────────────────────────────────────────┘
```

### Resilience Patterns Summary | लचीलापन पैटर्न

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    RESILIENCE PATTERNS WE'LL USE                        │
│                    हम इन पैटर्न का उपयोग करेंगे                          │
└─────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────┬──────────────────────────────────────────────────┐
    │ PATTERN         │ WHERE & WHY                                      │
    ├─────────────────┼──────────────────────────────────────────────────┤
    │ Circuit Breaker │ Razorpay, Database, External APIs                │
    │ सर्किट ब्रेकर    │ Prevents cascade failures                        │
    │                 │ जब सेवा fail हो, उसे call करना बंद करें           │
    ├─────────────────┼──────────────────────────────────────────────────┤
    │ Retry with      │ All external calls                               │
    │ Backoff         │ Try again with increasing delays                 │
    │ पुनः प्रयास      │ 1s → 2s → 4s → 8s → fail                        │
    ├─────────────────┼──────────────────────────────────────────────────┤
    │ Timeout         │ All HTTP calls                                   │
    │ समय सीमा        │ Don't wait forever                               │
    │                 │ Default: 30s for payments, 10s for others        │
    ├─────────────────┼──────────────────────────────────────────────────┤
    │ Bulkhead        │ Thread pools per service                         │
    │ बल्कहेड         │ Payment failures don't affect gift browsing      │
    │                 │ भुगतान विफलता से अन्य सेवाएं प्रभावित न हों       │
    ├─────────────────┼──────────────────────────────────────────────────┤
    │ Fallback        │ When service fails, return cached/default        │
    │ फॉलबैक          │ Show cached event details if service down        │
    ├─────────────────┼──────────────────────────────────────────────────┤
    │ Idempotency     │ All payment operations                           │
    │ समदर्शिता       │ Same request twice = same result                 │
    │                 │ दो बार भेजने पर भी एक ही परिणाम                   │
    ├─────────────────┼──────────────────────────────────────────────────┤
    │ Compensating    │ Saga pattern for payments                        │
    │ Transaction     │ If step 3 fails, undo step 1 and 2               │
    │ प्रतिपूरक लेनदेन│ अगर कुछ गलत हो, पहले के कदम वापस करें            │
    └─────────────────┴──────────────────────────────────────────────────┘
```

---

## 7. Multi-Language Support (Hindi) - बहुभाषी समर्थन

### Internationalization (i18n) Strategy | अंतर्राष्ट्रीयकरण रणनीति

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    LANGUAGE SUPPORT - भाषा समर्थन                        │
└─────────────────────────────────────────────────────────────────────────┘

    SUPPORTED LANGUAGES - समर्थित भाषाएं:
    ────────────────────────────────────────

    ┌──────────┬───────────────┬────────────────────────────────────────┐
    │ Language │ Code          │ Coverage                               │
    ├──────────┼───────────────┼────────────────────────────────────────┤
    │ English  │ en            │ 100% (Default)                         │
    │ Hindi    │ hi            │ 100% (Primary Indian)                  │
    │ Marathi  │ mr            │ Future                                 │
    │ Tamil    │ ta            │ Future                                 │
    │ Telugu   │ te            │ Future                                 │
    │ Bengali  │ bn            │ Future                                 │
    └──────────┴───────────────┴────────────────────────────────────────┘
```

### Translation Implementation | अनुवाद कार्यान्वयन

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    i18n FILE STRUCTURE                                  │
└─────────────────────────────────────────────────────────────────────────┘

    frontend/src/assets/i18n/
    ├── en.json          # English translations
    └── hi.json          # Hindi translations

    Example: en.json
    ─────────────────
    {
      "common": {
        "welcome": "Welcome",
        "login": "Login",
        "signup": "Sign Up",
        "logout": "Logout",
        "save": "Save",
        "cancel": "Cancel",
        "submit": "Submit",
        "loading": "Loading...",
        "error": "Something went wrong"
      },
      "payment": {
        "title": "Payment Details",
        "amount": "Amount",
        "contribution": "Your Contribution",
        "platformFee": "Platform Fee",
        "gatewayFee": "Payment Gateway Fee",
        "total": "Total Amount",
        "payNow": "Pay Now",
        "processing": "Processing payment...",
        "success": "Payment Successful!",
        "failed": "Payment Failed",
        "retry": "Try Again",
        "receiptSent": "Receipt sent to your email"
      },
      "fund": {
        "createFund": "Create Fund",
        "fundName": "Fund Name",
        "targetAmount": "Target Amount",
        "minContribution": "Minimum Contribution",
        "contribute": "Contribute",
        "contributors": "Contributors",
        "progress": "Progress",
        "fundedOf": "funded of",
        "anonymous": "Anonymous"
      }
    }

    Example: hi.json
    ─────────────────
    {
      "common": {
        "welcome": "स्वागत है",
        "login": "लॉगिन करें",
        "signup": "साइन अप करें",
        "logout": "लॉगआउट",
        "save": "सहेजें",
        "cancel": "रद्द करें",
        "submit": "जमा करें",
        "loading": "लोड हो रहा है...",
        "error": "कुछ गलत हो गया"
      },
      "payment": {
        "title": "भुगतान विवरण",
        "amount": "राशि",
        "contribution": "आपका योगदान",
        "platformFee": "प्लेटफॉर्म शुल्क",
        "gatewayFee": "पेमेंट गेटवे शुल्क",
        "total": "कुल राशि",
        "payNow": "अभी भुगतान करें",
        "processing": "भुगतान प्रक्रिया में है...",
        "success": "भुगतान सफल!",
        "failed": "भुगतान विफल",
        "retry": "पुनः प्रयास करें",
        "receiptSent": "रसीद आपके ईमेल पर भेजी गई"
      },
      "fund": {
        "createFund": "फंड बनाएं",
        "fundName": "फंड का नाम",
        "targetAmount": "लक्ष्य राशि",
        "minContribution": "न्यूनतम योगदान",
        "contribute": "योगदान दें",
        "contributors": "योगदानकर्ता",
        "progress": "प्रगति",
        "fundedOf": "जमा हुआ, लक्ष्य",
        "anonymous": "गुमनाम"
      }
    }
```

### UI with Hindi | हिंदी में यूआई

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    PAYMENT UI - HINDI VERSION                           │
│                    भुगतान पृष्ठ - हिंदी संस्करण                           │
└─────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────────────────┐
    │  🌐 [English] [हिंदी ✓]                                         │
    │                                                                 │
    │  ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━ │
    │                                                                 │
    │  🎁 राहुल और प्रिया की शादी                                      │
    │     Honeymoon Fund में योगदान दें                               │
    │                                                                 │
    │  ┌───────────────────────────────────────────────────────────┐  │
    │  │                                                           │  │
    │  │  🏝️ हनीमून फंड - मालदीव ट्रिप                              │  │
    │  │                                                           │  │
    │  │  हमारी खूबसूरत शुरुआत में सहयोग करें!                       │  │
    │  │  मालदीव में एक सप्ताह का सपना साकार करने में               │  │
    │  │  मदद करें।                                                 │  │
    │  │                                                           │  │
    │  │  प्रगति: ████████████░░░░░░░░  ₹2,45,000 / ₹4,00,000       │  │
    │  │                                             (61%)         │  │
    │  │                                                           │  │
    │  └───────────────────────────────────────────────────────────┘  │
    │                                                                 │
    │  योगदान राशि दर्ज करें:                                         │
    │  ┌──────────────────────────────────────────────┐              │
    │  │  ₹ [____5000____]                            │              │
    │  └──────────────────────────────────────────────┘              │
    │                                                                 │
    │  जल्दी चुनें: [₹1,000] [₹2,500] [₹5,000] [₹10,000]              │
    │                                                                 │
    │  शुभकामना संदेश (वैकल्पिक):                                      │
    │  ┌──────────────────────────────────────────────┐              │
    │  │  शादी की बहुत-बहुत बधाई! 🎉                    │              │
    │  └──────────────────────────────────────────────┘              │
    │                                                                 │
    │  [ ] मेरा नाम गुप्त रखें                                        │
    │                                                                 │
    │  ───────────────────────────────────────────────────────────   │
    │  भुगतान विवरण:                                                  │
    │                                                                 │
    │  आपका योगदान:              ₹5,000                               │
    │  प्लेटफॉर्म शुल्क (2.5%):    ₹125                                │
    │  पेमेंट शुल्क (2%):          ₹100                                │
    │  ─────────────────────────────────                             │
    │  कुल भुगतान:                ₹5,225                               │
    │                                                                 │
    │  ✓ जोड़े को पूरे ₹5,000 मिलेंगे                                  │
    │                                                                 │
    │           [ 💳 अभी भुगतान करें ]                                 │
    │                                                                 │
    │  🔒 सुरक्षित भुगतान - Razorpay द्वारा संचालित                    │
    │                                                                 │
    └─────────────────────────────────────────────────────────────────┘
```

### Language Detection | भाषा पहचान

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    AUTO LANGUAGE DETECTION                              │
└─────────────────────────────────────────────────────────────────────────┘

    DETECTION PRIORITY - पहचान प्राथमिकता:
    ────────────────────────────────────────

    1. User Preference (Saved in profile)
       उपयोगकर्ता की पसंद (प्रोफाइल में सहेजी)
       
    2. URL Parameter (?lang=hi)
       URL पैरामीटर

    3. Browser Language (Accept-Language header)
       ब्राउज़र भाषा

    4. Default: English
       डिफ़ॉल्ट: अंग्रेज़ी

    CODE EXAMPLE:
    ─────────────

    // Angular service
    @Injectable()
    export class LanguageService {
      
      detectLanguage(): string {
        // 1. Check user preference
        const saved = localStorage.getItem('preferred_language');
        if (saved) return saved;
        
        // 2. Check URL parameter
        const urlLang = this.route.snapshot.queryParams['lang'];
        if (urlLang && ['en', 'hi'].includes(urlLang)) return urlLang;
        
        // 3. Check browser language
        const browserLang = navigator.language.split('-')[0];
        if (browserLang === 'hi') return 'hi';
        
        // 4. Default
        return 'en';
      }
      
      setLanguage(lang: string): void {
        localStorage.setItem('preferred_language', lang);
        this.translate.use(lang);
      }
    }
```

### Notification Templates (Bilingual) | द्विभाषी सूचना टेम्पलेट

```
┌─────────────────────────────────────────────────────────────────────────┐
│              EMAIL TEMPLATE - CONTRIBUTION RECEIVED                     │
│              ईमेल टेम्पलेट - योगदान प्राप्त                              │
└─────────────────────────────────────────────────────────────────────────┘

    Subject: 🎉 You received ₹{{amount}} for {{eventName}}!
    विषय: 🎉 आपको {{eventName}} के लिए ₹{{amount}} मिले!

    ┌─────────────────────────────────────────────────────────────────┐
    │                                                                 │
    │  Dear {{hostName}},                                            │
    │  प्रिय {{hostName}},                                           │
    │                                                                 │
    │  Great news! You received a contribution for your              │
    │  {{fundName}}.                                                 │
    │                                                                 │
    │  बधाई हो! आपको {{fundName}} के लिए योगदान मिला है।              │
    │                                                                 │
    │  ───────────────────────────────────────────────────────────   │
    │                                                                 │
    │  Contribution Details / योगदान विवरण:                          │
    │                                                                 │
    │  From / किसने दिया:     {{contributorName}}                     │
    │  Amount / राशि:        ₹{{amount}}                              │
    │  Message / संदेश:      "{{message}}"                           │
    │                                                                 │
    │  ───────────────────────────────────────────────────────────   │
    │                                                                 │
    │  Fund Progress / फंड की प्रगति:                                 │
    │  ₹{{currentAmount}} / ₹{{targetAmount}} ({{percentage}}%)      │
    │                                                                 │
    │  ███████████████░░░░░  {{percentage}}%                         │
    │                                                                 │
    │  ───────────────────────────────────────────────────────────   │
    │                                                                 │
    │        [ View Dashboard / डैशबोर्ड देखें ]                       │
    │                                                                 │
    │  With love,                                                     │
    │  GiftWish Team                                                  │
    │                                                                 │
    └─────────────────────────────────────────────────────────────────┘
```

---

## 8. Tech Stack Decisions (The WHY)

### Backend: Java Spring Boot

**Why Spring Boot?**
- 🏢 **Enterprise-ready**: Used by 60%+ of Fortune 500 companies
- 🔐 **Security**: Spring Security is battle-tested
- 📦 **Ecosystem**: Massive library support
- 📈 **Scalability**: Easy to scale horizontally
- 💼 **Career**: Most demanded backend skill in India

**DSA Application**: You'll implement caching strategies (LRU), graph algorithms for recommendations, and efficient data structures for real-time availability.

### Database: PostgreSQL (NeonDB)

**Why PostgreSQL?**
- 🎯 **ACID compliance**: Critical for gift reservations (no double-booking)
- 🔍 **Complex queries**: JOINs for relational data
- 📊 **JSON support**: Flexible schema when needed
- 💰 **NeonDB**: Serverless, auto-scaling, generous free tier

**System Design Learning**: You'll learn about indexing strategies, connection pooling, and database normalization.

### Frontend: Angular (Recommended)

**Why Angular over React/Vue?**

| Aspect | Angular | React | Vue |
|--------|---------|-------|-----|
| Learning Curve | Steeper (teaches more) | Moderate | Gentle |
| Structure | Opinionated (good for learning) | Flexible | Flexible |
| TypeScript | Native | Optional | Optional |
| Enterprise Use | High | High | Moderate |
| Full Framework | Yes (routing, forms, HTTP) | No (need libraries) | Partial |

**Recommendation**: Angular forces you to learn proper architecture patterns (modules, services, dependency injection). This discipline will make you a better developer.

### Message Queue: Apache Kafka

**Why Kafka?**
- 📧 **Async Processing**: Email/SMS notifications shouldn't block user actions
- 🔄 **Event Sourcing**: Track all gift activities for analytics
- 📈 **Scalability**: Handle traffic spikes (wedding season!)
- 🎓 **Learning**: Industry-standard for distributed systems

**Where we'll use it**:
1. Sending email notifications
2. SMS alerts for gift reservations
3. Analytics event streaming
4. Real-time dashboard updates

### Containerization: Docker + Kubernetes

**Why?**
- 🚀 **Consistency**: "Works on my machine" eliminated
- 📦 **Microservices ready**: Each service independently deployable
- ⚖️ **Auto-scaling**: K8s handles traffic spikes
- 🎓 **Industry Standard**: Essential DevOps skill

---

## 9. System Architecture

### High-Level Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              GIFTWISH PORTAL                                │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│   ┌─────────────┐    ┌─────────────┐    ┌─────────────┐                    │
│   │   Angular   │    │   Mobile    │    │   Admin     │                    │
│   │   Web App   │    │    App      │    │   Portal    │                    │
│   └──────┬──────┘    └──────┬──────┘    └──────┬──────┘                    │
│          │                  │                   │                           │
│          └──────────────────┼───────────────────┘                           │
│                             │                                               │
│                             ▼                                               │
│                    ┌────────────────┐                                       │
│                    │  API Gateway   │  (Rate Limiting, Auth, Routing)       │
│                    │  (Spring Cloud)│                                       │
│                    └────────┬───────┘                                       │
│                             │                                               │
│          ┌──────────────────┼──────────────────┐                           │
│          │                  │                  │                           │
│          ▼                  ▼                  ▼                           │
│   ┌─────────────┐   ┌─────────────┐   ┌─────────────┐                     │
│   │   User      │   │   Event     │   │   Gift      │                     │
│   │  Service    │   │  Service    │   │  Service    │                     │
│   └──────┬──────┘   └──────┬──────┘   └──────┬──────┘                     │
│          │                 │                  │                           │
│          └─────────────────┼──────────────────┘                           │
│                            │                                               │
│                            ▼                                               │
│          ┌─────────────────────────────────────┐                          │
│          │            Apache Kafka             │                          │
│          │    (Event Bus / Message Queue)      │                          │
│          └─────────────────┬───────────────────┘                          │
│                            │                                               │
│          ┌─────────────────┼─────────────────┐                            │
│          │                 │                 │                            │
│          ▼                 ▼                 ▼                            │
│   ┌─────────────┐  ┌─────────────┐  ┌─────────────┐                      │
│   │Notification │  │  Analytics  │  │   Payment   │                      │
│   │  Service    │  │   Service   │  │   Service   │                      │
│   └─────────────┘  └─────────────┘  └─────────────┘                      │
│                                                                           │
│   ┌───────────────────────────────────────────────────────────────┐      │
│   │                      Data Layer                                │      │
│   │  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐      │      │
│   │  │PostgreSQL│  │  Redis   │  │   S3     │  │Elasticsearch│    │      │
│   │  │ (NeonDB) │  │ (Cache)  │  │ (Images) │  │ (Search)   │    │      │
│   │  └──────────┘  └──────────┘  └──────────┘  └──────────┘      │      │
│   └───────────────────────────────────────────────────────────────┘      │
│                                                                           │
└───────────────────────────────────────────────────────────────────────────┘
```

### Microservices Breakdown

| Service | Responsibility | Tech |
|---------|---------------|------|
| **API Gateway** | Routing, rate limiting, auth validation | Spring Cloud Gateway |
| **User Service** | Authentication, profiles, roles | Spring Security + JWT |
| **Event Service** | Events, wishlists, invitations | Spring Boot + JPA |
| **Gift Service** | Reservations, contributions | Spring Boot + JPA |
| **Notification Service** | Email, SMS, push | Kafka Consumer + SendGrid |
| **Payment Service** | Payment processing | Razorpay/Stripe SDK |
| **Analytics Service** | Metrics, reporting | Kafka + TimescaleDB |

---

## 10. Database Design

### Entity Relationship Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         DATABASE SCHEMA                                      │
└─────────────────────────────────────────────────────────────────────────────┘

    ┌──────────────┐         ┌──────────────┐         ┌──────────────┐
    │    USERS     │         │    EVENTS    │         │  WISHLISTS   │
    ├──────────────┤         ├──────────────┤         ├──────────────┤
    │ id (PK)      │────┐    │ id (PK)      │────┐    │ id (PK)      │
    │ email (UK)   │    │    │ host_id (FK) │◄───┘    │ event_id(FK) │◄──┐
    │ password_hash│    │    │ title        │         │ name         │   │
    │ full_name    │    │    │ event_type   │         │ description  │   │
    │ phone        │    │    │ event_date   │         │ display_order│   │
    │ avatar_url   │    │    │ venue        │    ┌────│ created_at   │   │
    │ role         │    │    │ unique_code  │    │    └──────────────┘   │
    │ created_at   │    │    │ status       │    │                       │
    └──────────────┘    │    │ created_at   │    │    ┌──────────────┐   │
           │            │    └──────────────┘    │    │WISHLIST_ITEMS│   │
           │            │           │            │    ├──────────────┤   │
           │            │           │            └───►│ id (PK)      │   │
           │            │           │                 │ wishlist_id  │◄──┘
           │            │           │                 │ name         │
           │            │           │                 │ description  │
           │            │           │                 │ image_url    │
           │            │           │                 │ price        │
           │            │           │                 │ qty_needed   │
           │            │           │                 │ qty_reserved │
           │            │           │                 │ allow_contrib│
           │            │           │                 │ status       │
           │            │           │                 └──────┬───────┘
           │            │           │                        │
           │            │           ▼                        │
           │            │    ┌──────────────┐                │
           │            │    │ INVITATIONS  │                │
           │            │    ├──────────────┤                │
           │            │    │ id (PK)      │                │
           │            └───►│ event_id(FK) │                │
           │                 │ guest_id(FK) │◄───────────────┤
           │                 │ guest_email  │                │
           │                 │ invite_code  │                │
           │                 │ status       │                │
           │                 │ plus_ones    │                │
           │                 └──────────────┘                │
           │                                                 │
           │    ┌──────────────┐         ┌──────────────┐   │
           │    │GIFT_RESERVA- │         │CONTRIBUTIONS │   │
           │    │   TIONS      │         ├──────────────┤   │
           │    ├──────────────┤         │ id (PK)      │   │
           └───►│ id (PK)      │         │ item_id (FK) │◄──┘
                │ item_id (FK) │◄────────│ guest_id(FK) │◄──┐
                │ guest_id(FK) │◄──┐     │ amount       │   │
                │ quantity     │   │     │ message      │   │
                │ message      │   │     │ is_anonymous │   │
                │ is_anonymous │   │     │ payment_stat │   │
                │ status       │   │     │ transaction_id│  │
                └──────────────┘   │     └──────────────┘   │
                                   │                        │
                                   └────────────────────────┘
```

### Table Definitions

#### USERS
```sql
CREATE TABLE users (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email           VARCHAR(255) UNIQUE NOT NULL,
    password_hash   VARCHAR(255),
    full_name       VARCHAR(100) NOT NULL,
    phone           VARCHAR(20),
    avatar_url      VARCHAR(500),
    role            VARCHAR(20) DEFAULT 'GUEST',  -- HOST, GUEST, ADMIN
    email_verified  BOOLEAN DEFAULT FALSE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### EVENTS
```sql
CREATE TABLE events (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    host_id         UUID REFERENCES users(id),
    title           VARCHAR(200) NOT NULL,
    description     TEXT,
    event_type      VARCHAR(50),  -- WEDDING, ANNIVERSARY, BABY_SHOWER, BIRTHDAY
    event_date      DATE NOT NULL,
    venue           VARCHAR(200),
    venue_address   TEXT,
    cover_image_url VARCHAR(500),
    unique_code     VARCHAR(20) UNIQUE,
    is_public       BOOLEAN DEFAULT FALSE,
    status          VARCHAR(20) DEFAULT 'DRAFT',  -- DRAFT, ACTIVE, COMPLETED, CANCELLED
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### WISHLIST_ITEMS
```sql
CREATE TABLE wishlist_items (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    wishlist_id           UUID REFERENCES wishlists(id),
    name                  VARCHAR(200) NOT NULL,
    description           TEXT,
    image_url             VARCHAR(500),
    product_url           VARCHAR(500),
    price                 DECIMAL(10,2),
    quantity_needed       INT DEFAULT 1,
    quantity_reserved     INT DEFAULT 0,
    priority              VARCHAR(20) DEFAULT 'MEDIUM',  -- HIGH, MEDIUM, LOW
    allow_contributions   BOOLEAN DEFAULT FALSE,
    contribution_target   DECIMAL(10,2),
    contribution_received DECIMAL(10,2) DEFAULT 0,
    status                VARCHAR(30) DEFAULT 'AVAILABLE',  -- AVAILABLE, PARTIALLY_RESERVED, FULLY_RESERVED
    created_at            TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Critical index for availability checks
CREATE INDEX idx_wishlist_items_status ON wishlist_items(wishlist_id, status);
```

---

## 11. User Journeys

### Host Journey (Event Creator)

```
┌─────────────────────────────────────────────────────────────────────────┐
│                          👰🤵 HOST JOURNEY                               │
└─────────────────────────────────────────────────────────────────────────┘

    ┌─────────┐     ┌─────────┐     ┌─────────┐     ┌─────────┐
    │ Sign Up │────►│ Create  │────►│  Add    │────►│ Create  │
    │ / Login │     │  Event  │     │ Details │     │Wishlist │
    └─────────┘     └─────────┘     └─────────┘     └─────────┘
                                                          │
    ┌─────────────────────────────────────────────────────┘
    │
    ▼
    ┌─────────┐     ┌─────────┐     ┌─────────┐     ┌─────────┐
    │  Add    │────►│ Enable  │────►│  Send   │────►│  Track  │
    │  Items  │     │ Pooling │     │ Invites │     │Dashboard│
    └─────────┘     └─────────┘     └─────────┘     └─────────┘
                                                          │
    ┌─────────────────────────────────────────────────────┘
    │
    ▼
    ┌─────────┐
    │  Send   │
    │Thank You│
    └─────────┘

    Steps:
    1. 📝 Sign Up/Login - Create account or authenticate
    2. 🎉 Create Event - Wedding, Anniversary, Baby Shower, etc.
    3. 📋 Add Details - Date, venue, timeline, dress code
    4. 🎁 Create Wishlists - Categories like Kitchen, Electronics
    5. ➕ Add Items - Name, price, image, where to buy
    6. 💰 Enable Pooling - For expensive items (group gifting)
    7. 📨 Send Invitations - Email, WhatsApp, shareable link
    8. 📊 Track Dashboard - See RSVPs, reservations, contributions
    9. 💌 Send Thank You - Personalized messages to guests
```

### Guest Journey (Invitee)

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           👥 GUEST JOURNEY                               │
└─────────────────────────────────────────────────────────────────────────┘

    ┌─────────┐     ┌─────────┐     ┌─────────┐     ┌─────────┐
    │ Receive │────►│  Open   │────►│  View   │────►│ Browse  │
    │ Invite  │     │  Link   │     │ Details │     │Wishlist │
    └─────────┘     └─────────┘     └─────────┘     └─────────┘
                                                          │
                                          ┌───────────────┴───────────────┐
                                          │                               │
                                          ▼                               ▼
                                    ┌─────────┐                     ┌─────────┐
                                    │ Reserve │                     │Contribute│
                                    │Full Gift│                     │ to Pool │
                                    └────┬────┘                     └────┬────┘
                                         │                               │
                                         └───────────────┬───────────────┘
                                                         │
                                                         ▼
                                                   ┌─────────┐
                                                   │ Confirm │
                                                   │ & RSVP  │
                                                   └────┬────┘
                                                        │
                                                        ▼
                                                   ┌─────────┐
                                                   │ Attend  │
                                                   │  Event  │
                                                   └─────────┘

    Decision Point:
    ┌────────────────────────────────────────────────────────────┐
    │  💡 Guest can choose:                                      │
    │                                                            │
    │  Option A: Reserve Full Gift                               │
    │  └── "I'll bring the Mixer Grinder" (mark as reserved)     │
    │                                                            │
    │  Option B: Contribute to Pool                              │
    │  └── "I'll contribute ₹5000 towards the LED TV"            │
    └────────────────────────────────────────────────────────────┘
```

---

## 12. Critical Flows

### Gift Reservation Flow (Handling Concurrency)

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    GIFT RESERVATION FLOW                                 │
│              (Critical: Prevents Double Booking)                         │
└─────────────────────────────────────────────────────────────────────────┘

    👤 Guest              🌐 Frontend           🎁 Gift Service          🐘 Database
        │                      │                      │                      │
        │ Click "Reserve"      │                      │                      │
        │─────────────────────►│                      │                      │
        │                      │ POST /reserve        │                      │
        │                      │─────────────────────►│                      │
        │                      │                      │                      │
        │                      │                      │ BEGIN TRANSACTION    │
        │                      │                      │─────────────────────►│
        │                      │                      │                      │
        │                      │                      │ SELECT ... FOR UPDATE│
        │                      │                      │─────────────────────►│
        │                      │                      │    (Lock the row)    │
        │                      │                      │◄─────────────────────│
        │                      │                      │                      │
        │                      │               ┌──────┴──────┐               │
        │                      │               │  Available? │               │
        │                      │               └──────┬──────┘               │
        │                      │                      │                      │
        │                      │         ┌────────────┴────────────┐         │
        │                      │         │                         │         │
        │                      │        YES                        NO        │
        │                      │         │                         │         │
        │                      │         ▼                         ▼         │
        │                      │  ┌─────────────┐          ┌─────────────┐   │
        │                      │  │UPDATE qty   │          │  ROLLBACK   │   │
        │                      │  │INSERT reserv│          │             │   │
        │                      │  │COMMIT       │          │             │   │
        │                      │  └──────┬──────┘          └──────┬──────┘   │
        │                      │         │                        │          │
        │                      │         ▼                        ▼          │
        │                      │◄── 201 Created          ◄── 409 Conflict    │
        │◄─── 🎉 Success! ─────│                                             │
        │     OR                                                             │
        │◄─── ❌ Already taken ─────────────────────────────────────────────│

    WHY THIS MATTERS (DSA/System Design):
    ┌────────────────────────────────────────────────────────────────────────┐
    │ Without "SELECT FOR UPDATE" (Pessimistic Locking):                     │
    │                                                                        │
    │ Time    Guest A              Database              Guest B             │
    │ ────    ───────              ────────              ───────             │
    │ T1      Read qty=1                                                     │
    │ T2                                                 Read qty=1          │
    │ T3      Check: 1>0 ✓                                                   │
    │ T4                                                 Check: 1>0 ✓        │
    │ T5      Reserve (qty=0)                                                │
    │ T6                                                 Reserve (qty=-1) ❌ │
    │                                                                        │
    │ RESULT: Double booking! Same gift reserved by two guests.              │
    └────────────────────────────────────────────────────────────────────────┘
```

### Group Gifting / Contribution Flow

```
┌─────────────────────────────────────────────────────────────────────────┐
│                      GROUP GIFTING FLOW                                  │
│           (Multiple guests contribute to expensive items)                │
└─────────────────────────────────────────────────────────────────────────┘

    Target: ₹50,000 LED TV

    ┌──────────┐    ┌──────────┐    ┌──────────┐
    │ Guest 1  │    │ Guest 2  │    │ Guest 3  │
    │ ₹15,000  │    │ ₹20,000  │    │ ₹15,000  │
    └────┬─────┘    └────┬─────┘    └────┬─────┘
         │               │               │
         └───────────────┼───────────────┘
                         │
                         ▼
              ┌─────────────────────┐
              │   Payment Gateway   │
              │   (Razorpay/Stripe) │
              └──────────┬──────────┘
                         │
                         ▼
              ┌─────────────────────┐
              │   Gift Service      │
              │   ─────────────     │
              │   Contribution 1: ✓ │
              │   Contribution 2: ✓ │
              │   Contribution 3: ✓ │
              │   ─────────────     │
              │   Total: ₹50,000    │
              │   Target: ₹50,000   │
              │   Status: FUNDED ✓  │
              └──────────┬──────────┘
                         │
                         ▼
              ┌─────────────────────┐
              │   Kafka Event       │
              │   "gift.funded"     │
              └──────────┬──────────┘
                         │
         ┌───────────────┼───────────────┐
         │               │               │
         ▼               ▼               ▼
    ┌─────────┐    ┌─────────┐    ┌─────────┐
    │ Notify  │    │ Notify  │    │ Notify  │
    │ Guest 1 │    │ Guest 2 │    │ Guest 3 │
    │  🎉     │    │  🎉     │    │  🎉     │
    └─────────┘    └─────────┘    └─────────┘
         │               │               │
         └───────────────┼───────────────┘
                         │
                         ▼
                   ┌─────────┐
                   │ Notify  │
                   │  Host   │
                   │  🎉     │
                   └─────────┘
```

### Kafka Event Flow

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        KAFKA EVENT FLOW                                  │
│              (Async Processing & Event-Driven Architecture)              │
└─────────────────────────────────────────────────────────────────────────┘

                              PRODUCERS
    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
    │User Service │    │Event Service│    │Gift Service │
    └──────┬──────┘    └──────┬──────┘    └──────┬──────┘
           │                  │                  │
           ▼                  ▼                  ▼
    ┌─────────────────────────────────────────────────────┐
    │                   KAFKA CLUSTER                      │
    ├─────────────────────────────────────────────────────┤
    │                                                      │
    │  ┌─────────────────┐  ┌─────────────────┐          │
    │  │ user-events     │  │ event-updates   │          │
    │  │ ───────────     │  │ ─────────────   │          │
    │  │ • user.created  │  │ • event.created │          │
    │  │ • user.verified │  │ • event.updated │          │
    │  │ • user.login    │  │ • invite.sent   │          │
    │  └─────────────────┘  └─────────────────┘          │
    │                                                      │
    │  ┌─────────────────┐  ┌─────────────────┐          │
    │  │ gift-activities │  │ notifications   │          │
    │  │ ──────────────  │  │ ─────────────   │          │
    │  │ • gift.reserved │  │ • email.send    │          │
    │  │ • gift.funded   │  │ • sms.send      │          │
    │  │ • contrib.made  │  │ • push.send     │          │
    │  └─────────────────┘  └─────────────────┘          │
    │                                                      │
    └─────────────────────────────────────────────────────┘
           │                  │                  │
           ▼                  ▼                  ▼
                           CONSUMERS
    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
    │Notification │    │ Analytics   │    │   Search    │
    │  Service    │    │  Service    │    │  Indexer    │
    └─────────────┘    └─────────────┘    └─────────────┘

    WHY KAFKA? (System Design Learning)
    ┌────────────────────────────────────────────────────────────────────────┐
    │ 1. DECOUPLING: Services don't need to know about each other           │
    │ 2. RESILIENCE: If notification service is down, messages are buffered │
    │ 3. SCALABILITY: Add more consumers during peak (wedding season)       │
    │ 4. AUDIT TRAIL: All events are logged and can be replayed            │
    └────────────────────────────────────────────────────────────────────────┘
```

---

## 13. State Machines

### Event Lifecycle States

```
┌─────────────────────────────────────────────────────────────────────────┐
│                       EVENT STATE MACHINE                                │
└─────────────────────────────────────────────────────────────────────────┘

                              ┌─────────┐
                              │  START  │
                              └────┬────┘
                                   │
                                   ▼
                              ┌─────────┐
                    ┌────────►│  DRAFT  │◄────────┐
                    │         └────┬────┘         │
                    │              │              │
                    │              │ Publish      │
                    │              ▼              │
                    │         ┌─────────┐         │
                    │         │ ACTIVE  │─────────┤
                    │         └────┬────┘         │
                    │              │              │
              Cancel│              │              │ Cancel
                    │   ┌──────────┴──────────┐  │
                    │   │                     │  │
                    │   │ Event Date Passed   │  │
                    │   │                     │  │
                    │   ▼                     │  │
                    │ ┌─────────┐             │  │
                    │ │COMPLETED│             │  │
                    │ └────┬────┘             │  │
                    │      │                  │  │
                    │      │ Archive          │  │
                    │      ▼                  │  │
                    │ ┌─────────┐    ┌────────┴──┐
                    │ │ARCHIVED │    │ CANCELLED │
                    │ └─────────┘    └───────────┘
                    │      │               │
                    │      ▼               ▼
                    │    ┌───────────────────┐
                    └────│       END         │
                         └───────────────────┘
```

### Gift Item States

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    GIFT ITEM STATE MACHINE                               │
└─────────────────────────────────────────────────────────────────────────┘

                              ┌───────────┐
                              │ AVAILABLE │◄──────────────────────────────┐
                              └─────┬─────┘                               │
                                    │                                     │
                        ┌───────────┴───────────┐                         │
                        │                       │                         │
                   Some Reserved           All Reserved            Reservation
                        │                       │                   Cancelled
                        ▼                       ▼                         │
               ┌─────────────────┐     ┌────────────────┐                │
               │   PARTIALLY     │────►│    FULLY       │────────────────┘
               │   RESERVED      │     │   RESERVED     │
               └─────────────────┘     └────────────────┘


    For Group Gifting Items:
                              ┌───────────┐
                              │ AVAILABLE │
                              │ (Pool)    │
                              └─────┬─────┘
                                    │
                            Contribution Made
                                    │
                                    ▼
                         ┌─────────────────────┐
                         │  PARTIALLY FUNDED   │◄─────────┐
                         │   (₹15K of ₹50K)    │          │
                         └──────────┬──────────┘          │
                                    │                     │
                      ┌─────────────┴─────────────┐       │
                      │                           │       │
                 Target Reached              More Contrib │
                      │                           │       │
                      ▼                           └───────┘
                ┌───────────┐
                │  FULLY    │
                │  FUNDED   │
                └───────────┘
```

### Gift Reservation States

```
┌─────────────────────────────────────────────────────────────────────────┐
│                 GIFT RESERVATION STATE MACHINE                           │
└─────────────────────────────────────────────────────────────────────────┘

                    ┌──────────┐
                    │ RESERVED │──────────────────────────┐
                    └────┬─────┘                          │
                         │                                │
              Guest confirms                        Guest cancels
                 purchase                                 │
                         │                                │
                         ▼                                │
                   ┌───────────┐                          │
                   │ PURCHASED │                          │
                   └─────┬─────┘                          │
                         │                                │
              Marked as delivered                         │
                         │                                │
                         ▼                                ▼
                   ┌───────────┐                   ┌───────────┐
                   │ DELIVERED │                   │ CANCELLED │
                   └───────────┘                   └───────────┘
```

---

## 14. DSA & System Design Concepts

### Where You'll Apply DSA

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    DSA CONCEPTS IN ACTION                                │
└─────────────────────────────────────────────────────────────────────────┘

┌───────────────────────────────────────────────────────────────────────┐
│                                                                       │
│  ┌─────────────────────────────────────────────────────────────────┐ │
│  │  LRU CACHE                                                       │ │
│  │  ─────────                                                       │ │
│  │  Where: Session tokens, user profiles, popular wishlist items    │ │
│  │  Why: O(1) get/put operations, automatic eviction               │ │
│  │  Implementation: Redis with TTL or custom LinkedHashMap          │ │
│  │                                                                   │ │
│  │  Code Example:                                                    │ │
│  │  ┌───────────────────────────────────────────────────────────┐   │ │
│  │  │ @Cacheable(value = "users", key = "#userId")              │   │ │
│  │  │ public User findById(UUID userId) {                       │   │ │
│  │  │     return userRepository.findById(userId);               │   │ │
│  │  │ }                                                         │   │ │
│  │  └───────────────────────────────────────────────────────────┘   │ │
│  └─────────────────────────────────────────────────────────────────┘ │
│                                                                       │
│  ┌─────────────────────────────────────────────────────────────────┐ │
│  │  TRIE (Prefix Tree)                                             │ │
│  │  ─────────────────                                              │ │
│  │  Where: Gift search autocomplete, user search                   │ │
│  │  Why: O(m) search where m = length of search term              │ │
│  │  Implementation: Elasticsearch or custom Trie for in-memory     │ │
│  │                                                                   │ │
│  │  Visual:                                                         │ │
│  │           (root)                                                 │ │
│  │          /      \                                                │ │
│  │         m        t                                               │ │
│  │        /          \                                              │ │
│  │       i            v                                             │ │
│  │      / \            \                                            │ │
│  │     x   c           (end) ← "tv"                                 │ │
│  │    /     \                                                       │ │
│  │  (end)   r                                                       │ │
│  │   ↑      \                                                       │ │
│  │  "mix"   o → w → a → v → e → (end) ← "microwave"                │ │
│  └─────────────────────────────────────────────────────────────────┘ │
│                                                                       │
│  ┌─────────────────────────────────────────────────────────────────┐ │
│  │  PRIORITY QUEUE / HEAP                                          │ │
│  │  ────────────────────                                           │ │
│  │  Where: Notification ordering, rate limiting buckets            │ │
│  │  Why: O(log n) insert, O(1) peek, process urgent items first   │ │
│  │                                                                   │ │
│  │  Example: Notifications sorted by priority                       │ │
│  │  ┌─────────────────────────────────────────────────────────────┐ │ │
│  │  │ PriorityQueue<Notification> queue = new PriorityQueue<>(   │ │ │
│  │  │     Comparator.comparing(Notification::getPriority)        │ │ │
│  │  │                .thenComparing(Notification::getCreatedAt)  │ │ │
│  │  │ );                                                         │ │ │
│  │  └─────────────────────────────────────────────────────────────┘ │ │
│  └─────────────────────────────────────────────────────────────────┘ │
│                                                                       │
│  ┌─────────────────────────────────────────────────────────────────┐ │
│  │  BLOOM FILTER                                                   │ │
│  │  ────────────                                                   │ │
│  │  Where: Duplicate invitation check, spam detection              │ │
│  │  Why: Memory-efficient probabilistic data structure             │ │
│  │  Trade-off: May have false positives, never false negatives     │ │
│  │                                                                   │ │
│  │  Use Case:                                                       │ │
│  │  Before sending invitation, check if email already invited:     │ │
│  │  - Bloom says NO → Definitely not invited, proceed              │ │
│  │  - Bloom says YES → Might be invited, check database            │ │
│  └─────────────────────────────────────────────────────────────────┘ │
│                                                                       │
│  ┌─────────────────────────────────────────────────────────────────┐ │
│  │  GRAPH + BFS                                                    │ │
│  │  ───────────                                                    │ │
│  │  Where: Gift recommendations, "Users who liked X also liked Y"  │ │
│  │  Why: Traverse relationships efficiently                        │ │
│  │                                                                   │ │
│  │  Graph Structure:                                                │ │
│  │     [User A] ───reserved──→ [Mixer]                             │ │
│  │         │                      ↑                                 │ │
│  │         └──reserved──→ [Blender] ←──reserved── [User B]         │ │
│  │                                                                   │ │
│  │  BFS from [Mixer]: Find all users who reserved similar items    │ │
│  └─────────────────────────────────────────────────────────────────┘ │
│                                                                       │
└───────────────────────────────────────────────────────────────────────┘
```

### System Design Patterns

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    SYSTEM DESIGN PATTERNS                                │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ 1. SAGA PATTERN                                                         │
│    ────────────                                                         │
│    Where: Payment + Reservation (distributed transaction)               │
│                                                                         │
│    Problem: How to maintain consistency across microservices?           │
│                                                                         │
│    ┌──────────┐    ┌──────────┐    ┌──────────┐                       │
│    │ Reserve  │───►│ Process  │───►│ Confirm  │                       │
│    │   Gift   │    │ Payment  │    │  Both    │                       │
│    └──────────┘    └────┬─────┘    └──────────┘                       │
│                         │                                               │
│                    Payment Failed                                       │
│                         │                                               │
│                         ▼                                               │
│                   ┌───────────┐                                         │
│                   │ Rollback  │  ← Compensating Transaction             │
│                   │Reservation│                                         │
│                   └───────────┘                                         │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ 2. CQRS (Command Query Responsibility Segregation)                      │
│    ─────                                                                │
│    Where: Analytics dashboard (read-heavy) vs Gift Service (write)      │
│                                                                         │
│         WRITES                              READS                       │
│    ┌─────────────┐                    ┌─────────────┐                  │
│    │Gift Service │                    │  Analytics  │                  │
│    │  (Commands) │                    │  (Queries)  │                  │
│    └──────┬──────┘                    └──────┬──────┘                  │
│           │                                  │                          │
│           ▼                                  ▼                          │
│    ┌─────────────┐      Sync         ┌─────────────┐                  │
│    │ PostgreSQL  │─────────────────►│ TimescaleDB │                  │
│    │  (Primary)  │    (via Kafka)    │ (Read Opt.) │                  │
│    └─────────────┘                   └─────────────┘                  │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ 3. CIRCUIT BREAKER                                                      │
│    ───────────────                                                      │
│    Where: External API calls (Payment gateway, Email service)           │
│                                                                         │
│    States:                                                              │
│    ┌────────┐   Failure threshold    ┌────────┐                        │
│    │ CLOSED │───────reached─────────►│  OPEN  │                        │
│    │(Normal)│                        │(Reject)│                        │
│    └───┬────┘◄──────────────────────┬└────────┘                        │
│        │         Success            │    │                              │
│        │                            │    │ Timeout                      │
│        │                            │    ▼                              │
│        │                       ┌──────────┐                            │
│        └───────────────────────│HALF-OPEN │                            │
│              Success           │ (Test)   │                            │
│                                └──────────┘                            │
│                                                                         │
│    Implementation: Resilience4j library in Spring Boot                  │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ 4. RATE LIMITING (Token Bucket Algorithm)                               │
│    ─────────────                                                        │
│    Where: API Gateway - prevent abuse                                   │
│                                                                         │
│    ┌─────────────────────────────────────────┐                         │
│    │              TOKEN BUCKET               │                         │
│    │  ┌─────────────────────────────────┐   │                         │
│    │  │ 🪙 🪙 🪙 🪙 🪙 🪙 🪙 🪙 🪙 🪙  │   │ ← Max 10 tokens          │
│    │  └─────────────────────────────────┘   │                         │
│    │                                         │                         │
│    │  Refill: 1 token/second                │                         │
│    │  Each request consumes 1 token         │                         │
│    │  No tokens = Request rejected (429)    │                         │
│    └─────────────────────────────────────────┘                         │
│                                                                         │
│    Config Example:                                                      │
│    - 100 requests/minute for authenticated users                       │
│    - 20 requests/minute for guests                                     │
│    - 1000 requests/minute for premium hosts                            │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ 5. EVENT SOURCING                                                       │
│    ──────────────                                                       │
│    Where: Gift activity audit trail                                     │
│                                                                         │
│    Instead of storing just current state, store all events:             │
│                                                                         │
│    ┌──────────────────────────────────────────────────────────────────┐│
│    │ Event Store                                                      ││
│    ├──────────────────────────────────────────────────────────────────┤│
│    │ 1. GiftItemCreated    { itemId: 123, name: "TV", price: 50000 }  ││
│    │ 2. GiftItemReserved   { itemId: 123, guestId: 456, qty: 1 }      ││
│    │ 3. ReservationCancelled { itemId: 123, guestId: 456 }            ││
│    │ 4. ContributionMade   { itemId: 123, guestId: 789, amt: 5000 }   ││
│    │ 5. ContributionMade   { itemId: 123, guestId: 012, amt: 10000 }  ││
│    │ 6. GiftFullyFunded    { itemId: 123, totalContributions: 50000 } ││
│    └──────────────────────────────────────────────────────────────────┘│
│                                                                         │
│    Benefits:                                                            │
│    - Complete audit trail                                               │
│    - Can reconstruct state at any point in time                        │
│    - Debug issues by replaying events                                  │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 15. API Design

### RESTful API Conventions

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         API DESIGN                                       │
└─────────────────────────────────────────────────────────────────────────┘

Base URL: https://api.giftwish.com/v1

┌─────────────────────────────────────────────────────────────────────────┐
│ AUTHENTICATION                                                          │
├─────────────────────────────────────────────────────────────────────────┤
│ POST   /auth/register          - Register new user                      │
│ POST   /auth/login             - Login, receive JWT                     │
│ POST   /auth/refresh           - Refresh access token                   │
│ POST   /auth/logout            - Invalidate tokens                      │
│ POST   /auth/forgot-password   - Request password reset                 │
│ POST   /auth/reset-password    - Reset with token                       │
│ GET    /auth/oauth/google      - Google OAuth redirect                  │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ USERS                                                                   │
├─────────────────────────────────────────────────────────────────────────┤
│ GET    /users/me               - Get current user profile               │
│ PUT    /users/me               - Update profile                         │
│ PUT    /users/me/avatar        - Upload avatar                          │
│ DELETE /users/me               - Delete account                         │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ EVENTS                                                                  │
├─────────────────────────────────────────────────────────────────────────┤
│ GET    /events                 - List user's events (as host)           │
│ POST   /events                 - Create new event                       │
│ GET    /events/{id}            - Get event details                      │
│ PUT    /events/{id}            - Update event                           │
│ DELETE /events/{id}            - Soft delete event                      │
│ POST   /events/{id}/publish    - Publish draft event                    │
│ GET    /events/code/{code}     - Get event by invite code (public)      │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ WISHLISTS                                                               │
├─────────────────────────────────────────────────────────────────────────┤
│ GET    /events/{eventId}/wishlists              - List wishlists        │
│ POST   /events/{eventId}/wishlists              - Create wishlist       │
│ PUT    /wishlists/{id}                          - Update wishlist       │
│ DELETE /wishlists/{id}                          - Delete wishlist       │
│ PUT    /wishlists/{id}/reorder                  - Reorder wishlists     │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ WISHLIST ITEMS                                                          │
├─────────────────────────────────────────────────────────────────────────┤
│ GET    /wishlists/{wishlistId}/items            - List items            │
│ POST   /wishlists/{wishlistId}/items            - Add item              │
│ PUT    /items/{id}                              - Update item           │
│ DELETE /items/{id}                              - Delete item           │
│ POST   /items/{id}/reserve                      - Reserve gift          │
│ DELETE /items/{id}/reserve                      - Cancel reservation    │
│ POST   /items/{id}/contribute                   - Contribute to pool    │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ INVITATIONS                                                             │
├─────────────────────────────────────────────────────────────────────────┤
│ GET    /events/{eventId}/invitations            - List invitations      │
│ POST   /events/{eventId}/invitations            - Send invitations      │
│ POST   /events/{eventId}/invitations/bulk       - Bulk send             │
│ PUT    /invitations/{id}/rsvp                   - Update RSVP           │
│ DELETE /invitations/{id}                        - Cancel invitation     │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ RESPONSE FORMATS                                                        │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│ Success Response:                                                       │
│ {                                                                       │
│   "success": true,                                                      │
│   "data": { ... },                                                      │
│   "meta": {                                                             │
│     "page": 1,                                                          │
│     "limit": 20,                                                        │
│     "total": 150                                                        │
│   }                                                                     │
│ }                                                                       │
│                                                                         │
│ Error Response:                                                         │
│ {                                                                       │
│   "success": false,                                                     │
│   "error": {                                                            │
│     "code": "GIFT_ALREADY_RESERVED",                                    │
│     "message": "This gift has already been reserved by another guest",  │
│     "details": { "reservedBy": "Anonymous", "reservedAt": "..." }       │
│   }                                                                     │
│ }                                                                       │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘

HTTP Status Codes:
- 200 OK          - Successful GET/PUT
- 201 Created     - Successful POST
- 204 No Content  - Successful DELETE
- 400 Bad Request - Validation error
- 401 Unauthorized- Missing/invalid token
- 403 Forbidden   - No permission
- 404 Not Found   - Resource not found
- 409 Conflict    - Gift already reserved
- 429 Too Many    - Rate limited
- 500 Server Error- Unexpected error
```

---

## 16. Development Timeline

### 16-Week Gantt Chart

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    DEVELOPMENT TIMELINE (16 WEEKS)                       │
└─────────────────────────────────────────────────────────────────────────┘

Week    1    2    3    4    5    6    7    8    9   10   11   12   13   14   15   16
        │    │    │    │    │    │    │    │    │    │    │    │    │    │    │    │

PHASE 1: FOUNDATION
├─ Project Setup        ████
├─ DB Schema Design          ████
├─ User Service (Auth)           ████████
├─ OAuth2 Integration                    ████
├─ API Gateway                       ████████

PHASE 2: CORE FEATURES
├─ Event Service                              ████████
├─ Wishlist Management                                ████████
├─ Gift Reservations                                      ████████
├─ Concurrency Handling                                       ████
├─ Invitation System                                              ████████

PHASE 3: FRONTEND
├─ Angular Setup                         ████
├─ Auth Module                               ████████
├─ Event Dashboard                                   ████████████
├─ Wishlist UI                                               ████████████
├─ Guest View                                                        ████████

PHASE 4: INTEGRATION
├─ Kafka Setup                                                ████
├─ Notification Service                                           ████████
├─ Email Templates                                                    ████████
├─ WebSocket Updates                                                      ████████

PHASE 5: ADVANCED
├─ Group Gifting                                                  ████████████
├─ Payment Integration                                                    ████████████
├─ Analytics Dashboard                                                            ████████

PHASE 6: DEPLOYMENT
├─ Docker Containers                                                              ████████
├─ Kubernetes Setup                                                                   ████████
├─ CI/CD Pipeline                                                                         ████████
├─ Production Deploy                                                                          ████

TESTING (Parallel)
├─ Unit Tests                                         ████████████████████████████████████
├─ Integration Tests                                                  ████████████████████
├─ Performance Tests                                                                  ████████

DOCUMENTATION (Parallel)
├─ API Docs                                                       ████████████████
├─ Architecture Docs                                                                      ████████
├─ User Guide                                                                                 ████████

        │    │    │    │    │    │    │    │    │    │    │    │    │    │    │    │
Week    1    2    3    4    5    6    7    8    9   10   11   12   13   14   15   16
```

### Milestone Deliverables

| Week | Milestone | Deliverable | Learning Focus |
|------|-----------|-------------|----------------|
| 2 | M1 | Project skeleton, DB running | Spring Boot basics |
| 4 | M2 | User auth working (JWT) | Security, JWT |
| 6 | M3 | Events & wishlists CRUD | REST APIs, JPA |
| 8 | M4 | Gift reservations with locking | Concurrency, transactions |
| 10 | M5 | Frontend MVP | Angular architecture |
| 12 | M6 | Notifications via Kafka | Event-driven design |
| 14 | M7 | Payments working | External integrations |
| 16 | M8 | Production deployment | DevOps, K8s |

---

## 17. Folder Structure

```
giftwish-portal/
│
├── 📁 backend/
│   │
│   ├── 📁 api-gateway/                 # Spring Cloud Gateway
│   │   ├── src/main/java/
│   │   │   └── com/giftwish/gateway/
│   │   │       ├── config/             # Route configs, rate limiting
│   │   │       ├── filter/             # Auth filter, logging
│   │   │       └── GatewayApplication.java
│   │   ├── src/main/resources/
│   │   │   └── application.yml
│   │   └── pom.xml
│   │
│   ├── 📁 user-service/                # Authentication & Users
│   │   ├── src/main/java/
│   │   │   └── com/giftwish/user/
│   │   │       ├── config/             # Security config, JWT
│   │   │       ├── controller/         # REST endpoints
│   │   │       ├── dto/                # Request/Response DTOs
│   │   │       ├── entity/             # JPA entities
│   │   │       ├── exception/          # Custom exceptions
│   │   │       ├── repository/         # JPA repositories
│   │   │       ├── service/            # Business logic
│   │   │       └── UserServiceApplication.java
│   │   └── pom.xml
│   │
│   ├── 📁 event-service/               # Events & Wishlists
│   │   ├── src/main/java/
│   │   │   └── com/giftwish/event/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── entity/
│   │   │       ├── kafka/              # Event publishers
│   │   │       ├── repository/
│   │   │       └── service/
│   │   └── pom.xml
│   │
│   ├── 📁 gift-service/                # Reservations & Contributions
│   │   ├── src/main/java/
│   │   │   └── com/giftwish/gift/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── entity/
│   │   │       ├── kafka/
│   │   │       ├── repository/
│   │   │       └── service/
│   │   │           └── ReservationService.java  # Concurrency logic here!
│   │   └── pom.xml
│   │
│   ├── 📁 notification-service/        # Email, SMS, Push
│   │   ├── src/main/java/
│   │   │   └── com/giftwish/notification/
│   │   │       ├── kafka/              # Kafka consumers
│   │   │       ├── service/
│   │   │       │   ├── EmailService.java
│   │   │       │   └── SmsService.java
│   │   │       └── template/           # Email templates
│   │   └── pom.xml
│   │
│   ├── 📁 common/                      # Shared code
│   │   ├── src/main/java/
│   │   │   └── com/giftwish/common/
│   │   │       ├── dto/                # Shared DTOs
│   │   │       ├── exception/          # Common exceptions
│   │   │       └── util/               # Utilities
│   │   └── pom.xml
│   │
│   └── 📄 pom.xml                      # Parent POM
│
├── 📁 frontend/
│   └── 📁 giftwish-web/                # Angular Application
│       ├── src/
│       │   ├── app/
│       │   │   ├── core/               # Singleton services, guards
│       │   │   │   ├── auth/
│       │   │   │   ├── interceptors/
│       │   │   │   └── services/
│       │   │   ├── shared/             # Reusable components
│       │   │   │   ├── components/
│       │   │   │   ├── directives/
│       │   │   │   └── pipes/
│       │   │   ├── features/           # Feature modules
│       │   │   │   ├── auth/
│       │   │   │   ├── events/
│       │   │   │   ├── wishlists/
│       │   │   │   └── guest-view/
│       │   │   └── app.module.ts
│       │   ├── assets/
│       │   ├── environments/
│       │   └── styles/
│       ├── angular.json
│       └── package.json
│
├── 📁 infra/
│   ├── 📁 docker/
│   │   ├── Dockerfile.user-service
│   │   ├── Dockerfile.event-service
│   │   ├── Dockerfile.gift-service
│   │   ├── Dockerfile.notification-service
│   │   ├── Dockerfile.gateway
│   │   ├── Dockerfile.frontend
│   │   └── docker-compose.yml          # Local development
│   │
│   ├── 📁 k8s/
│   │   ├── namespaces/
│   │   ├── deployments/
│   │   ├── services/
│   │   ├── configmaps/
│   │   ├── secrets/
│   │   └── ingress/
│   │
│   └── 📁 scripts/
│       ├── setup-local.sh
│       ├── deploy-staging.sh
│       └── deploy-prod.sh
│
├── 📁 docs/
│   ├── 📁 api/
│   │   └── openapi.yaml               # API specification
│   ├── 📁 architecture/
│   │   ├── system-design.md
│   │   └── database-schema.md
│   └── 📁 runbook/
│       └── operations-guide.md
│
├── 📄 .gitignore
├── 📄 README.md
└── 📄 LICENSE
```

---

## 18. Learning Outcomes

### By Phase

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    LEARNING OUTCOMES BY PHASE                            │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ PHASE 1: Foundation                                                     │
├─────────────────────────────────────────────────────────────────────────┤
│ ✓ Spring Boot project structure                                         │
│ ✓ Spring Security fundamentals                                          │
│ ✓ JWT token lifecycle (access + refresh tokens)                         │
│ ✓ OAuth2 integration (social login)                                     │
│ ✓ Database design & normalization (1NF, 2NF, 3NF)                       │
│ ✓ JPA/Hibernate ORM basics                                              │
│ ✓ API Gateway patterns                                                  │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ PHASE 2: Core Features                                                  │
├─────────────────────────────────────────────────────────────────────────┤
│ ✓ REST API design principles                                            │
│ ✓ DTOs and validation                                                   │
│ ✓ Error handling strategies                                             │
│ ✓ Database transactions (ACID)                                          │
│ ✓ Pessimistic vs Optimistic locking                                     │
│ ✓ Race conditions and how to prevent them                               │
│ ✓ Integration testing                                                   │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ PHASE 3: Frontend                                                       │
├─────────────────────────────────────────────────────────────────────────┤
│ ✓ Angular modules and lazy loading                                      │
│ ✓ Component architecture                                                │
│ ✓ Reactive Forms vs Template Forms                                      │
│ ✓ RxJS Observables                                                      │
│ ✓ HTTP interceptors                                                     │
│ ✓ Route guards                                                          │
│ ✓ State management patterns                                             │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ PHASE 4: Integration                                                    │
├─────────────────────────────────────────────────────────────────────────┤
│ ✓ Apache Kafka fundamentals                                             │
│ ✓ Event-driven architecture                                             │
│ ✓ Producers and consumers                                               │
│ ✓ Message serialization                                                 │
│ ✓ WebSocket for real-time updates                                       │
│ ✓ Third-party integrations (SendGrid, Twilio)                           │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ PHASE 5: Advanced                                                       │
├─────────────────────────────────────────────────────────────────────────┤
│ ✓ Complex business logic implementation                                 │
│ ✓ Payment gateway integration                                           │
│ ✓ Webhooks and callbacks                                                │
│ ✓ Analytics and aggregation                                             │
│ ✓ Performance optimization                                              │
│ ✓ Caching strategies (Redis)                                            │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ PHASE 6: Deployment                                                     │
├─────────────────────────────────────────────────────────────────────────┤
│ ✓ Docker containerization                                               │
│ ✓ Multi-stage builds                                                    │
│ ✓ Docker Compose for local dev                                          │
│ ✓ Kubernetes basics (pods, deployments, services)                       │
│ ✓ ConfigMaps and Secrets                                                │
│ ✓ Horizontal Pod Autoscaling                                            │
│ ✓ CI/CD with GitHub Actions                                             │
│ ✓ Monitoring with Prometheus & Grafana                                  │
└─────────────────────────────────────────────────────────────────────────┘
```

### Skills Summary

```
┌─────────────────────────────────────────────────────────────────────────┐
│                       SKILLS YOU'LL GAIN                                 │
└─────────────────────────────────────────────────────────────────────────┘

    Backend Development          Frontend Development
    ───────────────────          ────────────────────
    ✓ Java 17+                   ✓ TypeScript
    ✓ Spring Boot 3.x            ✓ Angular 17+
    ✓ Spring Security            ✓ RxJS
    ✓ Spring Data JPA            ✓ Angular Material
    ✓ Spring Cloud Gateway       ✓ Responsive Design

    Database & Caching           DevOps & Cloud
    ──────────────────           ─────────────
    ✓ PostgreSQL                 ✓ Docker
    ✓ Redis                      ✓ Kubernetes
    ✓ Query optimization         ✓ GitHub Actions
    ✓ Indexing strategies        ✓ Prometheus/Grafana

    Architecture                 DSA Applied
    ────────────                 ───────────
    ✓ Microservices              ✓ Hash Maps (caching)
    ✓ Event-Driven               ✓ Priority Queues
    ✓ API Design                 ✓ Bloom Filters
    ✓ System Design              ✓ Graph algorithms

    ┌─────────────────────────────────────────────────────────────────┐
    │               INTERVIEW-READY TOPICS                            │
    ├─────────────────────────────────────────────────────────────────┤
    │ • "Explain how you handled concurrent gift reservations"        │
    │ • "Why did you choose Kafka over RabbitMQ?"                     │
    │ • "How do you prevent double-booking in your system?"           │
    │ • "Walk me through your microservices architecture"             │
    │ • "How did you implement group gifting?"                        │
    │ • "Explain your caching strategy"                               │
    │ • "How would you scale this to 1M users?"                       │
    └─────────────────────────────────────────────────────────────────┘
```

---

## Success Metrics

### Technical KPIs
- ✅ API response time < 200ms (p95)
- ✅ 99.9% uptime
- ✅ Zero duplicate gift reservations
- ✅ Support 1000 concurrent users

### Business KPIs
- ✅ Event creation completion rate > 80%
- ✅ Guest engagement rate > 60%
- ✅ Average gifts per wishlist > 15

---

## What's Next?

**Ready to start building?** Here's the suggested order:

1. ⬜ Set up the project structure (backend + frontend)
2. ⬜ Configure PostgreSQL (NeonDB)
3. ⬜ Build User Service with JWT authentication
4. ⬜ Create Event Service with basic CRUD
5. ⬜ Implement Gift Service with concurrency handling

---

*Document Version: 1.0*
*Created: November 2026*
*Author: Kiro AI*
