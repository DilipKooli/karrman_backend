package com.karrman.rider.fare.impl;

import com.karrman.rider.domain.SearchRequest;
import com.karrman.rider.fare.FareCalculator;
import com.karrman.rider.fare.rules.FareRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.Duration;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class StandardFareCalculator implements FareCalculator {

    private final FareRuleService fareRuleService; // central dynamic rule source

    @Override
    public BigDecimal calculateFare(SearchRequest req) {
        Map<String, BigDecimal> tierCfg = fareRuleService.getTierConfig(req.getTripType(), "Mini");
        BigDecimal base = tierCfg.get("base");
        BigDecimal perKm = tierCfg.get("perKm");
        BigDecimal perMin = tierCfg.get("perMin");

        BigDecimal distance = BigDecimal.valueOf(req.getDistance());
        BigDecimal eta = BigDecimal.valueOf(req.getEtaMinutes());

        BigDecimal fare = base.add(perKm.multiply(distance))
                .add(perMin.multiply(eta));

        // ---- Dynamic demand rules (Option 3) ----
        BigDecimal surgeMultiplier = fareRuleService.computeSurge(req.getFromLat(), req.getFromLon());
        BigDecimal tripTypeMultiplier = fareRuleService.getTripTypeMultiplier(req.getTripType());
        fare = fare.multiply(surgeMultiplier).multiply(tripTypeMultiplier);

        // Scheduled premium or discount
        if (req.getScheduledAt() != null) {
            Duration diff = Duration.between(Instant.now(), req.getScheduledAt());
            fare = fareRuleService.applySchedulingRule(fare, diff);
        }

        return fare.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getTripType() {
        return "regular"; // same calculator reused for airport with different rules
    }
}
