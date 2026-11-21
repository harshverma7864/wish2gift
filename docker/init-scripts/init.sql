-- =====================================
-- GiftWish Portal - Database Initialization
-- =====================================
-- This script runs when PostgreSQL container starts for the first time

-- Create extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";  -- For fuzzy text search

-- Grant permissions
GRANT ALL PRIVILEGES ON DATABASE giftwish TO giftwish_user;

-- Log initialization
DO $$
BEGIN
    RAISE NOTICE 'GiftWish database initialized successfully!';
END $$;
