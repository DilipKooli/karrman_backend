-- Schemas
CREATE SCHEMA IF NOT EXISTS atlas_driver_offer_bpp;

-- =============== DRIVER =================
CREATE TABLE IF NOT EXISTS atlas_driver_offer_bpp.driver (
    id              UUID PRIMARY KEY,
    name            VARCHAR(120) NOT NULL,
    phone           VARCHAR(20) UNIQUE NOT NULL,
    region          VARCHAR(80),
    status          VARCHAR(20) NOT NULL DEFAULT 'OFFLINE', -- OFFLINE, ONLINE, BUSY
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- =============== VEHICLE ================
CREATE TABLE IF NOT EXISTS atlas_driver_offer_bpp.vehicle (
    id                  UUID PRIMARY KEY,
    driver_id           UUID NOT NULL,
    registration_number VARCHAR(32) UNIQUE,
    model               VARCHAR(80),
    color               VARCHAR(40),
    rc_number           VARCHAR(64),
    insurance_valid_till DATE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_vehicle_driver
        FOREIGN KEY (driver_id) REFERENCES atlas_driver_offer_bpp.driver(id)
        ON DELETE CASCADE
);

-- ========== DRIVER AVAILABILITY =========
CREATE TABLE IF NOT EXISTS atlas_driver_offer_bpp.driver_availability (
    driver_id   UUID PRIMARY KEY,
    lat         DOUBLE PRECISION,
    lon         DOUBLE PRECISION,
    is_active   BOOLEAN NOT NULL DEFAULT FALSE,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_avail_driver
        FOREIGN KEY (driver_id) REFERENCES atlas_driver_offer_bpp.driver(id)
        ON DELETE CASCADE
);

-- ============== EARNINGS =================
CREATE TABLE IF NOT EXISTS atlas_driver_offer_bpp.driver_earning (
    id              UUID PRIMARY KEY,
    driver_id       UUID NOT NULL,
    trip_id         UUID,
    amount_minor    BIGINT NOT NULL,
    currency        VARCHAR(3) NOT NULL DEFAULT 'INR',
    status          VARCHAR(20) NOT NULL DEFAULT 'CAPTURED', -- CAPTURED, ADJUSTED, REFUNDED
    captured_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_earning_driver
        FOREIGN KEY (driver_id) REFERENCES atlas_driver_offer_bpp.driver(id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_driver_phone ON atlas_driver_offer_bpp.driver(phone);
CREATE INDEX IF NOT EXISTS idx_earn_driver ON atlas_driver_offer_bpp.driver_earning(driver_id);
CREATE INDEX IF NOT EXISTS idx_earn_captured_at ON atlas_driver_offer_bpp.driver_earning(captured_at);

-- touch updated_at trigger
CREATE OR REPLACE FUNCTION atlas_driver_offer_bpp.touch_updated_at()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = now();
  RETURN NEW;
END $$ LANGUAGE plpgsql;

DO $$
DECLARE t text;
BEGIN
  FOR t IN SELECT table_name
           FROM information_schema.tables
           WHERE table_schema = 'atlas_driver_offer_bpp'
             AND table_name IN ('driver','vehicle')
  LOOP
    EXECUTE format('DROP TRIGGER IF EXISTS trg_%I_updated ON atlas_driver_offer_bpp.%I', t, t);
    EXECUTE format('CREATE TRIGGER trg_%I_updated BEFORE UPDATE ON atlas_driver_offer_bpp.%I
                    FOR EACH ROW EXECUTE FUNCTION atlas_driver_offer_bpp.touch_updated_at()', t, t);
  END LOOP;
END $$;
