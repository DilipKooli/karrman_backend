CREATE TABLE atlas_app.fare_rule (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    trip_type VARCHAR(20) NOT NULL,
    vehicle_tier VARCHAR(20) NOT NULL,
    base_fare NUMERIC(10,2),
    per_km_rate NUMERIC(10,2),
    per_min_rate NUMERIC(10,2),
    waiting_rate NUMERIC(10,2),
    airport_fee NUMERIC(10,2),
    trip_type_multiplier NUMERIC(4,2),
    surge_min NUMERIC(4,2),
    surge_max NUMERIC(4,2),
    effective_from TIMESTAMP,
    effective_till TIMESTAMP,
    active BOOLEAN DEFAULT TRUE
);
