-- Required enums as CHECKs (simple & portable)
ALTER TABLE atlas_app.search_request
  ADD COLUMN trip_type VARCHAR(16) CHECK (trip_type IN ('regular','airport','outstation')),
  ADD COLUMN scheduled_at timestamptz,
  ADD COLUMN pickup_place_id text,
  ADD COLUMN drop_place_id text,
  ADD COLUMN eta_minutes integer,
  ADD COLUMN airport_option VARCHAR(4) CHECK (airport_option IN ('to','from')),
  ADD COLUMN pickup_geo jsonb,
  ADD COLUMN drop_geo jsonb,
  ADD COLUMN fare_hint numeric(10,2);  -- optional: client-proposed fare

-- For outstation stops (ordered waypoints)
CREATE TABLE IF NOT EXISTS atlas_app.outstation_stop (
  id uuid PRIMARY KEY DEFAULT public.gen_random_uuid(),
  search_request_id uuid NOT NULL REFERENCES atlas_app.search_request(id) ON DELETE CASCADE,
  stop_order smallint NOT NULL,
  stop_address text NOT NULL,
  stop_lat double precision,
  stop_lon double precision,
  stop_place_id text,
  stop_geo jsonb,
  created_at timestamptz NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX IF NOT EXISTS uq_outstation_stop_req_order
  ON atlas_app.outstation_stop(search_request_id, stop_order);
CREATE INDEX IF NOT EXISTS idx_outstation_stop_req ON atlas_app.outstation_stop(search_request_id);

-- Helpful indexes
CREATE INDEX IF NOT EXISTS idx_search_request_trip_type ON atlas_app.search_request(trip_type);
CREATE INDEX IF NOT EXISTS idx_search_request_scheduled ON atlas_app.search_request(scheduled_at);
CREATE INDEX IF NOT EXISTS idx_search_request_eta ON atlas_app.search_request(eta_minutes);
CREATE INDEX IF NOT EXISTS idx_search_request_geo_gin ON atlas_app.search_request USING GIN (pickup_geo, drop_geo);
