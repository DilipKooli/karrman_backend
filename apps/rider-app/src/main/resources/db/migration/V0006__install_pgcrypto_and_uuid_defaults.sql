-- Ensure gen_random_uuid() exists where used
CREATE EXTENSION IF NOT EXISTS pgcrypto WITH SCHEMA public;

-- Normalize UUID defaults to avoid search_path surprises
ALTER TABLE atlas_app.booking
  ALTER COLUMN id SET DEFAULT public.gen_random_uuid();
ALTER TABLE atlas_app.estimate
  ALTER COLUMN id SET DEFAULT public.gen_random_uuid();
ALTER TABLE atlas_app.quote
  ALTER COLUMN id SET DEFAULT public.gen_random_uuid();
ALTER TABLE atlas_app.ride
  ALTER COLUMN id SET DEFAULT public.gen_random_uuid();
ALTER TABLE atlas_app.rider
  ALTER COLUMN id SET DEFAULT public.gen_random_uuid();
ALTER TABLE atlas_app.sdk_event
  ALTER COLUMN id SET DEFAULT public.gen_random_uuid();
ALTER TABLE atlas_app.search_request
  ALTER COLUMN id SET DEFAULT public.gen_random_uuid();

ALTER TABLE atlas_driver_offer_bpp.ride_state
  ALTER COLUMN id SET DEFAULT public.gen_random_uuid();
ALTER TABLE atlas_driver_offer_bpp.ride_waypoint_meta
  ALTER COLUMN id SET DEFAULT public.gen_random_uuid();
ALTER TABLE atlas_driver_offer_bpp.trip_transaction
  ALTER COLUMN id SET DEFAULT public.gen_random_uuid();
-- Consider giving driver/vehicle/driver_earning ids defaults too if you want DB-side ids:
-- ALTER TABLE atlas_driver_offer_bpp.driver ALTER COLUMN id SET DEFAULT public.gen_random_uuid();
-- ALTER TABLE atlas_driver_offer_bpp.vehicle ALTER COLUMN id SET DEFAULT public.gen_random_uuid();
-- ALTER TABLE atlas_driver_offer_bpp.driver_earning ALTER COLUMN id SET DEFAULT public.gen_random_uuid();
