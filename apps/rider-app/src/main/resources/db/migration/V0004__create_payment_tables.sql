--CREATE TYPE atlas_app.payment_status AS ENUM (
--  'NOT_INITIATED',
--  'AWAITING_PAYMENT',
--  'PAID',
--  'FAILED',
--  'REFUNDED'
--);
--
--CREATE TABLE IF NOT EXISTS atlas_app.payment (
--  id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
--  booking_id           UUID NOT NULL UNIQUE,
--  amount_minor         BIGINT NOT NULL,
--  currency             VARCHAR(3) NOT NULL DEFAULT 'INR',
--  gateway              VARCHAR(32) NOT NULL,               -- e.g. RAZORPAY/STRIPE/MOCK
--  gateway_order_id     VARCHAR(128) UNIQUE,                -- created on initiate
--  gateway_payment_id   VARCHAR(128),                       -- set on success
--  status               atlas_app.payment_status NOT NULL DEFAULT 'NOT_INITIATED',
--  failure_reason       TEXT,
--  created_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
--  updated_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
--  CONSTRAINT fk_payment_booking FOREIGN KEY (booking_id)
--    REFERENCES atlas_app.booking(id) ON DELETE CASCADE
--);
--
--CREATE TABLE IF NOT EXISTS atlas_app.payment_audit (
--  id                   BIGSERIAL PRIMARY KEY,
--  payment_id           UUID NOT NULL,
--  event_type           VARCHAR(32) NOT NULL,               -- INITIATED/CONFIRMED/FAILED/REFUNDED/WEBHOOK_RECEIVED
--  payload              JSONB,
--  created_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
--  CONSTRAINT fk_payment_audit FOREIGN KEY (payment_id)
--    REFERENCES atlas_app.payment(id) ON DELETE CASCADE
--);
--
---- Touch trigger for updated_at
--CREATE OR REPLACE FUNCTION atlas_app.touch_payment_updated_at()
--RETURNS TRIGGER AS $$
--BEGIN NEW.updated_at = now(); RETURN NEW; END;
--$$ LANGUAGE plpgsql;
--
--DROP TRIGGER IF EXISTS trg_payment_updated ON atlas_app.payment;
--CREATE TRIGGER trg_payment_updated
--BEFORE UPDATE ON atlas_app.payment
--FOR EACH ROW EXECUTE FUNCTION atlas_app.touch_payment_updated_at();
--



-- Payments core schema in atlas_app

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS atlas_app.payment (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    booking_id          UUID NOT NULL REFERENCES atlas_app.booking(id) ON DELETE CASCADE,
    provider            VARCHAR(32) NOT NULL,                -- RAZORPAY | STRIPE | LOCAL
    mode                VARCHAR(16) NOT NULL,                -- PREPAID | COD
    method_type         VARCHAR(32),                         -- CARD | UPI | NETBANKING | WALLET | CASH
    status              VARCHAR(32) NOT NULL,                -- REQUIRES_PAYMENT_METHOD, ... SUCCEEDED, FAILED, CANCELLED, REFUNDED
    amount_minor        BIGINT NOT NULL,
    currency            VARCHAR(3) NOT NULL DEFAULT 'INR',
    customer_ref        VARCHAR(128),                        -- provider customer id/email/phone
    provider_payment_id VARCHAR(128),                        -- e.g. razorpay_payment_id
    client_secret       VARCHAR(128),                        -- if client needs secret to confirm
    metadata            JSONB DEFAULT '{}'::jsonb,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_payment_booking ON atlas_app.payment(booking_id);
CREATE INDEX IF NOT EXISTS idx_payment_status  ON atlas_app.payment(status);

CREATE TABLE IF NOT EXISTS atlas_app.payment_transaction (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    payment_id      UUID NOT NULL REFERENCES atlas_app.payment(id) ON DELETE CASCADE,
    type            VARCHAR(32) NOT NULL,   -- INTENT | CONFIRM | CAPTURE | REFUND | CANCEL | FAILURE
    status          VARCHAR(32) NOT NULL,   -- OK | ERROR
    amount_minor    BIGINT,
    reason          VARCHAR(128),
    provider_event  VARCHAR(128),
    payload         JSONB DEFAULT '{}'::jsonb,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- updated_at trigger
CREATE OR REPLACE FUNCTION atlas_app.touch_updated_at() RETURNS TRIGGER AS $$
BEGIN NEW.updated_at = now(); RETURN NEW; END; $$ LANGUAGE plpgsql;

DO $$
DECLARE t TEXT;
BEGIN
  FOR t IN SELECT table_name FROM information_schema.tables
           WHERE table_schema='atlas_app' AND table_name IN ('payment')
  LOOP
    EXECUTE format('DROP TRIGGER IF EXISTS trg_%I_updated ON atlas_app.%I', t, t);
    EXECUTE format('CREATE TRIGGER trg_%I_updated BEFORE UPDATE ON atlas_app.%I
                    FOR EACH ROW EXECUTE FUNCTION atlas_app.touch_updated_at()', t, t);
  END LOOP;
END $$;
