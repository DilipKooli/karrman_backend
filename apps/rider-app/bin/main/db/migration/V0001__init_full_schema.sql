-- =============================================================
-- SCHEMA INITIALIZATION
-- =============================================================
CREATE SCHEMA IF NOT EXISTS atlas_app;
CREATE SCHEMA IF NOT EXISTS atlas_driver_offer_bpp;

-- =============================================================
-- RIDER TABLE
-- =============================================================
CREATE TABLE atlas_app.rider (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255),
    phone_number VARCHAR(20),
    email VARCHAR(255),
    created_at TIMESTAMP DEFAULT now()
);

-- =============================================================
-- SEARCH REQUEST TABLE
-- =============================================================
CREATE TABLE atlas_app.search_request (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    rider_id UUID NOT NULL REFERENCES atlas_app.rider(id),
    from_location TEXT,
    to_location TEXT,
    from_lat DOUBLE PRECISION,
    from_lon DOUBLE PRECISION,
    to_lat DOUBLE PRECISION,
    to_lon DOUBLE PRECISION,
    distance DOUBLE PRECISION,
    valid_till TIMESTAMP,
    created_at TIMESTAMP DEFAULT now()
);

-- =============================================================
-- ESTIMATE TABLE
-- =============================================================
CREATE TABLE atlas_app.estimate (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id UUID REFERENCES atlas_app.search_request(id),
    estimated_fare NUMERIC(10,2),
    estimated_distance DOUBLE PRECISION,
    estimated_duration INTEGER,
    provider_id VARCHAR(100),
    provider_name VARCHAR(255),
    vehicle_type VARCHAR(100),
    currency VARCHAR(10) DEFAULT 'INR',
    status VARCHAR(50) DEFAULT 'AVAILABLE',
    valid_till TIMESTAMP,
    created_at TIMESTAMP DEFAULT now()
);

-- =============================================================
-- QUOTE TABLE
-- =============================================================
CREATE TABLE atlas_app.quote (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id UUID REFERENCES atlas_app.search_request(id),
    estimated_fare NUMERIC(10,2),
    vehicle_service_tier_type VARCHAR(100),
    valid_till TIMESTAMP,
    created_at TIMESTAMP DEFAULT now(),
    provider_id VARCHAR(100),
    provider_name VARCHAR(255)
);

-- =============================================================
-- BOOKING TABLE
-- =============================================================
CREATE TABLE atlas_app.booking (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    quote_id UUID REFERENCES atlas_app.quote(id),
    rider_id UUID REFERENCES atlas_app.rider(id),
    transaction_id VARCHAR(100),
    status VARCHAR(30) DEFAULT 'CONFIRMED',
    total_fare NUMERIC(10,2),
    fare NUMERIC(10,2) DEFAULT 0,
    currency VARCHAR(10) DEFAULT 'INR',
    distance DOUBLE PRECISION,
    estimated_duration INTEGER,
    from_lat DOUBLE PRECISION,
    from_lon DOUBLE PRECISION,
    to_lat DOUBLE PRECISION,
    to_lon DOUBLE PRECISION,
    pickup_address TEXT,
    drop_address TEXT,
    start_time TIMESTAMP,
    is_advanced_booking BOOLEAN DEFAULT FALSE,
    provider_id VARCHAR(100),
    provider_name VARCHAR(255),
    payment_method_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);

-- =============================================================
-- RIDE TABLE
-- =============================================================
CREATE TABLE atlas_app.ride (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_id UUID REFERENCES atlas_app.booking(id),
    status VARCHAR(50),
    chargeable_distance DOUBLE PRECISION,
    traveled_distance DOUBLE PRECISION,
    ride_start_time TIMESTAMP,
    ride_end_time TIMESTAMP,
    start_lat DOUBLE PRECISION,
    start_lon DOUBLE PRECISION,
    end_lat DOUBLE PRECISION,
    end_lon DOUBLE PRECISION,
    fare NUMERIC(10,2) DEFAULT 0,
    currency VARCHAR(10) DEFAULT 'INR',
    provider_id VARCHAR(100),
    provider_name VARCHAR(255),
    driver_id VARCHAR(100),
    driver_name VARCHAR(255),
    vehicle_id VARCHAR(100),
    vehicle_number VARCHAR(50),
    payment_method_id VARCHAR(100),
    payment_status VARCHAR(50),
    otp_code VARCHAR(20),
    rating NUMERIC(2,1),
    feedback TEXT,
    created_at TIMESTAMP DEFAULT now()
);

-- =============================================================
-- IDEMPOTENCY KEYS TABLE
-- =============================================================
CREATE TABLE atlas_app.idempotency_keys (
    key_id UUID PRIMARY KEY,
    raw_key VARCHAR(255),
    endpoint TEXT NOT NULL,
    response_json TEXT,
    status VARCHAR(20) DEFAULT 'IN_PROGRESS',
    error_message TEXT,
    created_at TIMESTAMP DEFAULT now(),
    last_updated TIMESTAMP DEFAULT now()
);

-- =============================================================
-- TRIP TRANSACTION TABLE (PROVIDER / DRIVER OFFER)
-- =============================================================
CREATE TABLE atlas_driver_offer_bpp.trip_transaction (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    trip_code VARCHAR(100),
    driver_id VARCHAR(100),
    vehicle_id VARCHAR(100),
    trip_start_time TIMESTAMP,
    trip_end_time TIMESTAMP,
    status VARCHAR(30),
    created_at TIMESTAMP DEFAULT now()
);
