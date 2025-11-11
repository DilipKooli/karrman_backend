-- ==============================================================
--  Schema: atlas_driver_offer_bpp
--  Purpose: Driver-side trip lifecycle + ride state persistence
--  Author : Migration aligned with Haskell dynamic-offer-driver-app
-- ==============================================================

CREATE SCHEMA IF NOT EXISTS atlas_driver_offer_bpp;

----------------------------------------------------------------------
-- TRIP TRANSACTION (durable trip ledger)
----------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS atlas_driver_offer_bpp.trip_transaction (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),       -- global trip ID
    booking_id UUID NOT NULL,                            -- cross-ref to atlas_app.booking
    rider_id   UUID NOT NULL,
    driver_id  UUID,
    vehicle_id UUID,
    provider_id VARCHAR(64),
    route_code  VARCHAR(64),
    status      VARCHAR(32) NOT NULL DEFAULT 'PENDING',  -- ENUM: PENDING/ACTIVE/COMPLETED/CANCELLED
    start_time  TIMESTAMPTZ,
    end_time    TIMESTAMPTZ,
    start_lat   DOUBLE PRECISION,
    start_lon   DOUBLE PRECISION,
    end_lat     DOUBLE PRECISION,
    end_lon     DOUBLE PRECISION,
    distance_meters INTEGER,
    fare_amount_minor BIGINT,                            -- amount in minor units (paise)
    currency VARCHAR(3) DEFAULT 'INR',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_trip_booking FOREIGN KEY (booking_id)
        REFERENCES atlas_app.booking(id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_trip_booking_id ON atlas_driver_offer_bpp.trip_transaction (booking_id);
CREATE INDEX IF NOT EXISTS idx_trip_status     ON atlas_driver_offer_bpp.trip_transaction (status);
CREATE INDEX IF NOT EXISTS idx_trip_driver_id  ON atlas_driver_offer_bpp.trip_transaction (driver_id);

----------------------------------------------------------------------
-- RIDE STATE (ephemeral live session mirror)
----------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS atlas_driver_offer_bpp.ride_state (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    trip_id UUID NOT NULL,     -- reference to trip_transaction
    booking_id UUID NOT NULL,  -- redundant join key for convenience
    driver_id UUID NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'NEW',  -- NEW / STARTED / ENDED / CANCELLED
    start_time TIMESTAMPTZ,
    end_time   TIMESTAMPTZ,
    start_lat  DOUBLE PRECISION,
    start_lon  DOUBLE PRECISION,
    end_lat    DOUBLE PRECISION,
    end_lon    DOUBLE PRECISION,
    traveled_distance DOUBLE PRECISION DEFAULT 0,
    chargeable_distance DOUBLE PRECISION DEFAULT 0,
    fare NUMERIC(12,2) DEFAULT 0,
    currency VARCHAR(10) DEFAULT 'INR',
    otp_code VARCHAR(20),
    tracking_url TEXT,
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ DEFAULT now(),
    CONSTRAINT fk_ride_trip FOREIGN KEY (trip_id)
        REFERENCES atlas_driver_offer_bpp.trip_transaction(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_ride_booking FOREIGN KEY (booking_id)
        REFERENCES atlas_app.booking(id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_ride_trip_id   ON atlas_driver_offer_bpp.ride_state(trip_id);
CREATE INDEX IF NOT EXISTS idx_ride_driver_id ON atlas_driver_offer_bpp.ride_state(driver_id);
CREATE INDEX IF NOT EXISTS idx_ride_status    ON atlas_driver_offer_bpp.ride_state(status);

----------------------------------------------------------------------
-- WAYPOINT META (telemetry aggregation snapshot)
----------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS atlas_driver_offer_bpp.ride_waypoint_meta (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ride_id UUID NOT NULL,
    last_processed_index INTEGER DEFAULT 0,
    last_update_at TIMESTAMPTZ DEFAULT now(),
    CONSTRAINT fk_meta_ride FOREIGN KEY (ride_id)
        REFERENCES atlas_driver_offer_bpp.ride_state(id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_meta_ride_id ON atlas_driver_offer_bpp.ride_waypoint_meta(ride_id);

----------------------------------------------------------------------
-- Generic trigger for updated_at consistency (same as Rider App)
----------------------------------------------------------------------

CREATE OR REPLACE FUNCTION atlas_driver_offer_bpp.touch_updated_at()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = now();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Attach triggers for automatic updated_at refresh
DO $$
DECLARE
  t text;
BEGIN
  FOR t IN SELECT table_name
           FROM information_schema.tables
           WHERE table_schema = 'atlas_driver_offer_bpp'
             AND table_name IN ('trip_transaction','ride_state','ride_waypoint_meta')
  LOOP
    EXECUTE format('DROP TRIGGER IF EXISTS trg_%I_updated ON atlas_driver_offer_bpp.%I', t, t);
    EXECUTE format('CREATE TRIGGER trg_%I_updated
                    BEFORE UPDATE ON atlas_driver_offer_bpp.%I
                    FOR EACH ROW
                    EXECUTE FUNCTION atlas_driver_offer_bpp.touch_updated_at()', t, t);
  END LOOP;
END $$;
