CREATE TABLE IF NOT EXISTS atlas_app.issue (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_id UUID,
    rider_id UUID,
    driver_id UUID,
    type VARCHAR(50),
    description TEXT NOT NULL,
    status VARCHAR(20) DEFAULT 'OPEN',
    messages JSONB DEFAULT '[]'::jsonb,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),

    CONSTRAINT fk_issue_booking FOREIGN KEY (booking_id) REFERENCES atlas_app.booking(id) ON DELETE SET NULL
);
CREATE INDEX IF NOT EXISTS idx_issue_rider_id ON atlas_app.issue(rider_id);
CREATE INDEX IF NOT EXISTS idx_issue_booking_id ON atlas_app.issue(booking_id);
