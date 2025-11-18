-- ================================================
--  V0011__seed_fare_rules.sql
--  Seeds default fare configurations
--  for regular, airport, and outstation trips
-- ================================================

INSERT INTO atlas_app.fare_rule (
    id, trip_type, vehicle_tier,
    base_fare, per_km_rate, per_min_rate,
    waiting_rate, airport_fee,
    trip_type_multiplier, surge_min, surge_max,
    effective_from, effective_till, active
)
VALUES
-- Regular Trips ----------------------------------
(gen_random_uuid(), 'regular', 'Mini', 50, 10, 0.50, 0.60, 0, 1.00, 1.00, 1.50, now(), null, true),
(gen_random_uuid(), 'regular', 'Sedan', 70, 12, 0.60, 0.70, 0, 1.00, 1.00, 1.50, now(), null, true),
(gen_random_uuid(), 'regular', 'SUV', 90, 15, 0.80, 0.80, 0, 1.00, 1.00, 1.50, now(), null, true),

-- Airport Trips ----------------------------------
(gen_random_uuid(), 'airport', 'Mini', 100, 14, 0.60, 0.70, 80, 1.20, 1.00, 1.60, now(), null, true),
(gen_random_uuid(), 'airport', 'Sedan', 120, 16, 0.70, 0.80, 100, 1.20, 1.00, 1.60, now(), null, true),
(gen_random_uuid(), 'airport', 'SUV', 150, 18, 0.80, 0.90, 120, 1.20, 1.00, 1.60, now(), null, true),

-- Outstation Trips -------------------------------
(gen_random_uuid(), 'outstation', 'Mini', 300, 12, 0.80, 0.90, 0, 1.50, 1.00, 1.40, now(), null, true),
(gen_random_uuid(), 'outstation', 'Sedan', 350, 14, 1.00, 1.00, 0, 1.50, 1.00, 1.40, now(), null, true),
(gen_random_uuid(), 'outstation', 'SUV', 400, 16, 1.20, 1.20, 0, 1.50, 1.00, 1.40, now(), null, true);
