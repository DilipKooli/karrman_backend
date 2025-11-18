-- 1) Create the new partitioned parent with the SAME columns
CREATE TABLE atlas_app.sdk_event_new (
  id UUID NOT NULL,
  event_type VARCHAR(100) NOT NULL,
  actor_type VARCHAR(20) NOT NULL,
  actor_id UUID,
  ride_id UUID,
  booking_id UUID,
  payload JSONB,
  created_at timestamptz NOT NULL DEFAULT now()
) PARTITION BY RANGE (created_at);

-- 2) Primary key must include partition key on partitioned tables
ALTER TABLE atlas_app.sdk_event_new
  ADD CONSTRAINT sdk_event_new_pk PRIMARY KEY (id, created_at);

-- 3) Indexes you want propagated to children
CREATE INDEX IF NOT EXISTS idx_sdk_event_new_actor_id ON atlas_app.sdk_event_new (actor_id);
CREATE INDEX IF NOT EXISTS idx_sdk_event_new_booking_id ON atlas_app.sdk_event_new (booking_id);
CREATE INDEX IF NOT EXISTS idx_sdk_event_new_created ON atlas_app.sdk_event_new (created_at);
CREATE INDEX IF NOT EXISTS idx_sdk_event_new_payload_gin ON atlas_app.sdk_event_new USING GIN (payload);

-- 4) Create a DEFAULT partition to catch all dates (avoids copy errors)
CREATE TABLE IF NOT EXISTS atlas_app.sdk_event_def
  PARTITION OF atlas_app.sdk_event_new
  DEFAULT;

-- 5) (Optional) Precreate the current & next month partitions
-- Adjust months as you like; repeat for rolling windows.
CREATE TABLE IF NOT EXISTS atlas_app.sdk_event_2025_11
  PARTITION OF atlas_app.sdk_event_new
  FOR VALUES FROM ('2025-11-01') TO ('2025-12-01');

CREATE TABLE IF NOT EXISTS atlas_app.sdk_event_2025_12
  PARTITION OF atlas_app.sdk_event_new
  FOR VALUES FROM ('2025-12-01') TO ('2026-01-01');

-- 6) Copy data in batches to avoid long locks (example: month-wise)
-- If the table is small, one INSERT…SELECT is fine; otherwise run multiple.
INSERT INTO atlas_app.sdk_event_new (id, event_type, actor_type, actor_id, ride_id, booking_id, payload, created_at)
SELECT id, event_type, actor_type, actor_id, ride_id, booking_id, payload, created_at
FROM atlas_app.sdk_event;

-- 7) Quick, atomic name swap (requires brief ACCESS EXCLUSIVE lock)
ALTER TABLE atlas_app.sdk_event RENAME TO sdk_event_old;
ALTER TABLE atlas_app.sdk_event_new RENAME TO sdk_event;

-- 8) Recreate any dependent views (if you had created views over sdk_event)
-- (not strictly needed if no views)

-- 9) (Optional) Backfill historical monthly partitions and move rows out of DEFAULT
-- Example for Oct 2025; repeat for each month containing data:
-- CREATE TABLE atlas_app.sdk_event_2025_10
--   PARTITION OF atlas_app.sdk_event
--   FOR VALUES FROM ('2025-10-01') TO ('2025-11-01');
-- INSERT INTO atlas_app.sdk_event (id, event_type, actor_type, actor_id, ride_id, booking_id, payload, created_at)
--   SELECT * FROM atlas_app.sdk_event
--   WHERE created_at >= '2025-10-01' AND created_at < '2025-11-01' AND
--         tableoid = 'atlas_app.sdk_event_def'::regclass;
-- DELETE FROM atlas_app.sdk_event_def
--   WHERE created_at >= '2025-10-01' AND created_at < '2025-11-01';

-- 10) Drop old table after validating consumers are happy
DROP TABLE atlas_app.sdk_event_old;
