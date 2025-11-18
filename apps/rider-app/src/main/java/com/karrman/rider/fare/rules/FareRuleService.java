package com.karrman.rider.fare.rules;

import com.karrman.rider.domain.FareRule;
import com.karrman.rider.domain.SearchRequest;
import com.karrman.rider.repository.FareRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class FareRuleService {

    private final FareRuleRepository fareRuleRepository;

    // Load tier configuration for trip type and vehicle tier
    public Map<String, BigDecimal> getTierConfig(String tripType, String tier) {
        return fareRuleRepository.findActiveByTripType(tripType).stream()
                .filter(r -> r.getVehicleTier().equalsIgnoreCase(tier))
                .findFirst()
                .map(r -> Map.of(
                        "base", safe(r.getBaseFare()),
                        "perKm", safe(r.getPerKmRate()),
                        "perMin", safe(r.getPerMinRate()),
                        "perMinWaiting", safe(r.getWaitingRate())
                ))
                .orElse(Map.of(
                        "base", bd(50),
                        "perKm", bd(10),
                        "perMin", bd(0.5),
                        "perMinWaiting", bd(0.6)
                ));
    }

    // Trip type multiplier
    public BigDecimal getTripTypeMultiplier(String tripType) {
        return fareRuleRepository.findActiveByTripType(tripType).stream()
                .map(FareRule::getTripTypeMultiplier)
                .findFirst()
                .orElse(BigDecimal.ONE);
    }

    // Surge (could be real-time from Redis or ML model later)
    public BigDecimal computeSurge(Double lat, Double lon) {
        double surge = ThreadLocalRandom.current().nextDouble(1.0, 2.0);
        return bd(surge).setScale(2, RoundingMode.HALF_UP);
    }

    // Airport pickup/drop fee
    public BigDecimal getAirportFee(String direction) {
        List<FareRule> airportRules = fareRuleRepository.findActiveByTripType("airport");
        if (airportRules.isEmpty()) return BigDecimal.ZERO;
        BigDecimal fee = airportRules.get(0).getAirportFee();
        return fee != null ? fee : BigDecimal.ZERO;
    }

    // ✅ NEW: Scheduling rule logic
    public BigDecimal applySchedulingRule(BigDecimal fare, Duration diff) {
        if (diff == null) return fare;
        if (diff.toHours() >= 24) {
            // 10% discount for booking a day early
            return fare.multiply(bd(0.9));
        } else if (diff.toMinutes() < 30) {
            // 10% premium for immediate rides
            return fare.multiply(bd(1.1));
        }
        return fare;
    }

    // ✅ NEW: Detect one-way outstation trips (no stops defined)
    public boolean isOneWay(SearchRequest req) {
        return req.getStops() == null || req.getStops().isEmpty();
    }

    // ✅ round-trip discount (from DB, else 1.0)
    public BigDecimal getRoundTripDiscount(String tripType) {
        return fareRuleRepository.findActiveByTripType(tripType).stream()
                .map(FareRule::getRoundTripDiscount)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(BigDecimal.ONE);
    }

    // ✅ one-way premium (from DB, else 1.0)
    public BigDecimal getOneWayPremium(String tripType) {
        return fareRuleRepository.findActiveByTripType(tripType).stream()
                .map(FareRule::getOneWayPremium)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(BigDecimal.ONE);
    }

    // Helpers
    private BigDecimal bd(double v) { return BigDecimal.valueOf(v); }

    private BigDecimal safe(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
