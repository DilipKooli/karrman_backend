-- =============================================================
-- ADD UNIQUE CONSTRAINT TO RIDER (for OTP auth)
-- =============================================================
ALTER TABLE atlas_app.rider
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT now(),
    ADD CONSTRAINT uq_rider_phone UNIQUE (phone_number);



-- Optional: add index for fast lookups by phone (for OTP validation)
CREATE INDEX IF NOT EXISTS idx_driver_phone
    ON atlas_driver_offer_bpp.driver (phone);
