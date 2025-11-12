-- Example: sdk_event by month (repeat pattern for others)
ALTER TABLE atlas_app.sdk_event
  PARTITION BY RANGE (created_at);

-- Create current + next 2 months (roll this forward in a job)
CREATE TABLE IF NOT EXISTS atlas_app.sdk_event_2025_11
  PARTITION OF atlas_app.sdk_event
  FOR VALUES FROM ('2025-11-01') TO ('2025-12-01');

CREATE TABLE IF NOT EXISTS atlas_app.sdk_event_2025_12
  PARTITION OF atlas_app.sdk_event
  FOR VALUES FROM ('2025-12-01') TO ('2026-01-01');
