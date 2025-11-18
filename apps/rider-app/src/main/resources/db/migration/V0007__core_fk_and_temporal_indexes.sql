-- Rider app: common access paths
CREATE INDEX IF NOT EXISTS idx_booking_rider ON atlas_app.booking (rider_id);
CREATE INDEX IF NOT EXISTS idx_booking_quote ON atlas_app.booking (quote_id);
CREATE INDEX IF NOT EXISTS idx_booking_created ON atlas_app.booking (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_ride_booking ON atlas_app.ride (booking_id);
CREATE INDEX IF NOT EXISTS idx_ride_created  ON atlas_app.ride (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_quote_request ON atlas_app.quote (request_id);
CREATE INDEX IF NOT EXISTS idx_estimate_request ON atlas_app.estimate (request_id);
CREATE INDEX IF NOT EXISTS idx_payment_created ON atlas_app.payment (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_payment_tx_payment_created ON atlas_app.payment_transaction (payment_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_sdk_event_created ON atlas_app.sdk_event (created_at);

-- Driver app: trip/ride lookups
CREATE INDEX IF NOT EXISTS idx_trip_created ON atlas_driver_offer_bpp.trip_transaction (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_trip_rider ON atlas_driver_offer_bpp.trip_transaction (rider_id);
CREATE INDEX IF NOT EXISTS idx_trip_vehicle ON atlas_driver_offer_bpp.trip_transaction (vehicle_id);
CREATE INDEX IF NOT EXISTS idx_ride_state_booking ON atlas_driver_offer_bpp.ride_state (booking_id);
CREATE INDEX IF NOT EXISTS idx_ride_state_updated ON atlas_driver_offer_bpp.ride_state (updated_at DESC);

-- Issues & support
CREATE INDEX IF NOT EXISTS idx_issue_created ON atlas_app.issue (created_at);
