package com.karrman.rider.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "fare_rule", schema = "atlas_app")
public class FareRule {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "trip_type", nullable = false)
    private String tripType; // regular | airport | outstation

    @Column(name = "vehicle_tier", nullable = false)
    private String vehicleTier; // Mini | Sedan | SUV

    @Column(name = "base_fare", precision = 10, scale = 2)
    private BigDecimal baseFare;

    @Column(name = "per_km_rate", precision = 10, scale = 2)
    private BigDecimal perKmRate;

    @Column(name = "per_min_rate", precision = 10, scale = 2)
    private BigDecimal perMinRate;

    @Column(name = "waiting_rate", precision = 10, scale = 2)
    private BigDecimal waitingRate;

    @Column(name = "airport_fee", precision = 10, scale = 2)
    private BigDecimal airportFee;

    @Column(name = "trip_type_multiplier", precision = 4, scale = 2)
    private BigDecimal tripTypeMultiplier;

    @Column(name = "surge_min", precision = 4, scale = 2)
    private BigDecimal surgeMin;

    @Column(name = "surge_max", precision = 4, scale = 2)
    private BigDecimal surgeMax;

    @Column(name = "effective_from")
    private Instant effectiveFrom;

    @Column(name = "effective_till")
    private Instant effectiveTill;

    @Column(name = "active")
    private boolean active;

//    @Column(name = "round_trip_discount", precision = 4, scale = 2)
//    private BigDecimal roundTripDiscount = BigDecimal.valueOf(0.85); // default 15% off
//
//    @Column(name = "one_way_premium", precision = 4, scale = 2)
//    private BigDecimal oneWayPremium = BigDecimal.valueOf(1.25); // default +25%

    @Builder.Default
    @Column(name = "round_trip_discount", precision = 4, scale = 2)
    private BigDecimal roundTripDiscount = BigDecimal.valueOf(0.85);

    @Builder.Default
    @Column(name = "one_way_premium", precision = 4, scale = 2)
    private BigDecimal oneWayPremium = BigDecimal.valueOf(1.25);

    @Builder.Default
    @Column(name = "is_round_trip")
    private boolean roundTrip = false;


}
