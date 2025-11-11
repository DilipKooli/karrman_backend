CREATE TABLE IF NOT EXISTS atlas_app.sdk_event (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_type VARCHAR(100) NOT NULL,
    actor_type VARCHAR(20) NOT NULL,  -- 'RIDER' or 'DRIVER'
    actor_id UUID,
    ride_id UUID,
    booking_id UUID,
    payload JSONB,
    created_at TIMESTAMPTZ DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_sdk_event_actor_id ON atlas_app.sdk_event(actor_id);
CREATE INDEX IF NOT EXISTS idx_sdk_event_type ON atlas_app.sdk_event(event_type);
