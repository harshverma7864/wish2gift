-- Initialize GiftWish database schemas
-- This script runs when PostgreSQL container starts for the first time

-- Create schemas for each service
CREATE SCHEMA IF NOT EXISTS users;
CREATE SCHEMA IF NOT EXISTS events;
CREATE SCHEMA IF NOT EXISTS gifts;
CREATE SCHEMA IF NOT EXISTS payments;
CREATE SCHEMA IF NOT EXISTS notifications;

-- Grant permissions
GRANT ALL PRIVILEGES ON SCHEMA users TO giftwish;
GRANT ALL PRIVILEGES ON SCHEMA events TO giftwish;
GRANT ALL PRIVILEGES ON SCHEMA gifts TO giftwish;
GRANT ALL PRIVILEGES ON SCHEMA payments TO giftwish;
GRANT ALL PRIVILEGES ON SCHEMA notifications TO giftwish;

-- Users Schema Tables
CREATE TABLE IF NOT EXISTS users.users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    phone VARCHAR(20),
    profile_image_url TEXT,
    email_verified BOOLEAN DEFAULT FALSE,
    phone_verified BOOLEAN DEFAULT FALSE,
    preferred_language VARCHAR(10) DEFAULT 'en',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Events Schema Tables
CREATE TABLE IF NOT EXISTS events.events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    event_name VARCHAR(255) NOT NULL,
    event_name_hi VARCHAR(255),
    event_type VARCHAR(50) NOT NULL,
    event_date DATE NOT NULL,
    venue VARCHAR(500),
    description TEXT,
    description_hi TEXT,
    cover_image_url TEXT,
    slug VARCHAR(100) UNIQUE,
    is_public BOOLEAN DEFAULT TRUE,
    status VARCHAR(20) DEFAULT 'DRAFT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS events.wishlist_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL REFERENCES events.events(id) ON DELETE CASCADE,
    item_name VARCHAR(255) NOT NULL,
    item_name_hi VARCHAR(255),
    description TEXT,
    description_hi TEXT,
    target_amount DECIMAL(12,2) NOT NULL,
    collected_amount DECIMAL(12,2) DEFAULT 0,
    item_type VARCHAR(50) DEFAULT 'CASH_FUND',
    image_url TEXT,
    priority INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS events.event_guests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL REFERENCES events.events(id) ON DELETE CASCADE,
    guest_name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    phone VARCHAR(20),
    rsvp_status VARCHAR(20) DEFAULT 'PENDING',
    number_of_guests INT DEFAULT 1,
    message TEXT,
    invited_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    responded_at TIMESTAMP
);

-- Gifts Schema Tables
CREATE TABLE IF NOT EXISTS gifts.cash_funds (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL,
    wishlist_item_id UUID,
    fund_name VARCHAR(255) NOT NULL,
    fund_name_hi VARCHAR(255),
    description TEXT,
    target_amount DECIMAL(12,2) NOT NULL,
    collected_amount DECIMAL(12,2) DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS gifts.fund_contributions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cash_fund_id UUID NOT NULL REFERENCES gifts.cash_funds(id),
    contributor_name VARCHAR(255) NOT NULL,
    contributor_email VARCHAR(255),
    contributor_phone VARCHAR(20),
    amount DECIMAL(12,2) NOT NULL,
    message TEXT,
    is_anonymous BOOLEAN DEFAULT FALSE,
    payment_id UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Payments Schema Tables
CREATE TABLE IF NOT EXISTS payments.payment_orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL,
    item_id UUID,
    razorpay_order_id VARCHAR(100) UNIQUE,
    amount DECIMAL(12,2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'INR',
    status VARCHAR(20) DEFAULT 'CREATED',
    contributor_name VARCHAR(255),
    contributor_email VARCHAR(255),
    contributor_phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS payments.payment_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id UUID NOT NULL REFERENCES payments.payment_orders(id),
    razorpay_payment_id VARCHAR(100) UNIQUE,
    razorpay_signature VARCHAR(255),
    amount DECIMAL(12,2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'INR',
    status VARCHAR(20) DEFAULT 'PENDING',
    payment_method VARCHAR(50),
    fee_amount DECIMAL(10,2),
    tax_amount DECIMAL(10,2),
    net_amount DECIMAL(12,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS payments.refunds (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transaction_id UUID NOT NULL REFERENCES payments.payment_transactions(id),
    razorpay_refund_id VARCHAR(100),
    amount DECIMAL(12,2) NOT NULL,
    reason TEXT,
    status VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS payments.payouts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    event_id UUID,
    amount DECIMAL(12,2) NOT NULL,
    account_number VARCHAR(50),
    ifsc_code VARCHAR(20),
    account_holder_name VARCHAR(255),
    upi_id VARCHAR(100),
    status VARCHAR(20) DEFAULT 'PENDING',
    razorpay_payout_id VARCHAR(100),
    processed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Notifications Schema Tables
CREATE TABLE IF NOT EXISTS notifications.notification_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) UNIQUE NOT NULL,
    subject_en VARCHAR(255),
    subject_hi VARCHAR(255),
    body_en TEXT,
    body_hi TEXT,
    template_type VARCHAR(50) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS notifications.notification_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipient_email VARCHAR(255),
    recipient_phone VARCHAR(20),
    template_name VARCHAR(100),
    channel VARCHAR(20) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    error_message TEXT,
    sent_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default notification templates
INSERT INTO notifications.notification_templates (name, subject_en, subject_hi, template_type) VALUES
('INVITATION', 'You are invited to {{eventName}}', '{{eventName}} में आपको आमंत्रित किया गया है', 'EMAIL'),
('CONTRIBUTION_RECEIVED', 'Thank you for your gift!', 'आपके उपहार के लिए धन्यवाद!', 'EMAIL'),
('RSVP_CONFIRMATION', 'RSVP Confirmed for {{eventName}}', '{{eventName}} के लिए RSVP पुष्टि', 'EMAIL'),
('PAYOUT_PROCESSED', 'Your payout has been processed', 'आपका भुगतान संसाधित हो गया है', 'EMAIL')
ON CONFLICT (name) DO NOTHING;

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_events_user_id ON events.events(user_id);
CREATE INDEX IF NOT EXISTS idx_events_slug ON events.events(slug);
CREATE INDEX IF NOT EXISTS idx_wishlist_event_id ON events.wishlist_items(event_id);
CREATE INDEX IF NOT EXISTS idx_guests_event_id ON events.event_guests(event_id);
CREATE INDEX IF NOT EXISTS idx_contributions_fund_id ON gifts.fund_contributions(cash_fund_id);
CREATE INDEX IF NOT EXISTS idx_orders_razorpay_id ON payments.payment_orders(razorpay_order_id);
CREATE INDEX IF NOT EXISTS idx_transactions_payment_id ON payments.payment_transactions(razorpay_payment_id);

COMMIT;
