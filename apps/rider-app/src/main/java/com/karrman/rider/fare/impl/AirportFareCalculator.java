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
public class AirportFareCalculator implements FareCalculator {
    private final StandardFareCalculator baseCalculator;
    private final FareRuleService fareRuleService;

    @Override
    public BigDecimal calculateFare(SearchRequest req) {
        BigDecimal fare = baseCalculator.calculateFare(req);
        BigDecimal airportFee = fareRuleService.getAirportFee(req.getAirportOption());
        return fare.add(airportFee).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getTripType() { return "airport"; }
}
