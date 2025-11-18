-- JSONB payloads frequently filtered / inspected
CREATE INDEX IF NOT EXISTS idx_issue_messages_gin ON atlas_app.issue USING GIN (messages);
CREATE INDEX IF NOT EXISTS idx_payment_metadata_gin ON atlas_app.payment USING GIN (metadata);
CREATE INDEX IF NOT EXISTS idx_payment_tx_payload_gin ON atlas_app.payment_transaction USING GIN (payload);
CREATE INDEX IF NOT EXISTS idx_sdk_event_payload_gin ON atlas_app.sdk_event USING GIN (payload);

-- Idempotency: avoid duplicate provider payments / events when field present
CREATE UNIQUE INDEX IF NOT EXISTS uq_payment_provider_payment_id
  ON atlas_app.payment (provider_payment_id)
  WHERE provider_payment_id IS NOT NULL;

-- If you store external idempotency keys per endpoint:
CREATE UNIQUE INDEX IF NOT EXISTS uq_idem_endpoint_rawkey
  ON atlas_app.idempotency_keys (endpoint, raw_key)
  WHERE raw_key IS NOT NULL;
