CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50),
    phone VARCHAR(15),
    date_of_birth VARCHAR(10),
    address VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    host_id UUID NOT NULL REFERENCES users(id),
    title VARCHAR(200) NOT NULL,
    title_hindi VARCHAR(200),
    event_type VARCHAR(30) NOT NULL,
    event_date DATE NOT NULL,
    venue VARCHAR(200),
    description VARCHAR(2000),
    description_hindi VARCHAR(2000),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_events_host ON events(host_id);

CREATE TABLE IF NOT EXISTS items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL REFERENCES events(id),
    name VARCHAR(200) NOT NULL,
    name_hindi VARCHAR(200),
    description VARCHAR(1000),
    target_amount NUMERIC(12,2) NOT NULL CHECK (target_amount > 0),
    item_type VARCHAR(20) NOT NULL,
    position INT NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_items_event ON items(event_id);

CREATE TABLE IF NOT EXISTS contributions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL REFERENCES events(id),
    item_id UUID REFERENCES items(id),
    guest_name VARCHAR(100) NOT NULL,
    guest_email VARCHAR(255) NOT NULL,
    guest_phone VARCHAR(15),
    message VARCHAR(500),
    anonymous BOOLEAN NOT NULL DEFAULT FALSE,
    amount NUMERIC(12,2) NOT NULL,
    total_paid NUMERIC(12,2) NOT NULL,
    razorpay_order_id VARCHAR(50) NOT NULL UNIQUE,
    razorpay_payment_id VARCHAR(50),
    status VARCHAR(10) NOT NULL DEFAULT 'CREATED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    paid_at TIMESTAMPTZ
);
CREATE INDEX IF NOT EXISTS idx_contributions_event ON contributions(event_id, status);

CREATE TABLE IF NOT EXISTS rsvps (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL REFERENCES events(id),
    guest_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(15),
    status VARCHAR(15) NOT NULL,
    guest_count INT NOT NULL,
    message VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (event_id, email)
);
