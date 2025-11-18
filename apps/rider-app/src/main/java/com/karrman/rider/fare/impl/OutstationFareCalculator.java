//package com.karrman.rider.fare.impl;
//
//import com.karrman.rider.domain.SearchRequest;
//import com.karrman.rider.fare.FareCalculator;
//import com.karrman.rider.fare.rules.FareRuleService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Component;
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.time.Instant;
//import java.time.Duration;
//import java.util.Map;
//
//@Component
//@RequiredArgsConstructor
//public class OutstationFareCalculator implements FareCalculator {
//
//    private final FareRuleService fareRuleService;
//
//    @Override
//    public BigDecimal calculateFare(SearchRequest req) {
//        Map<String, BigDecimal> tierCfg = fareRuleService.getTierConfig("outstation", "Sedan");
//        BigDecimal base = tierCfg.get("base");
//        BigDecimal perKm = tierCfg.get("perKm");
//        BigDecimal waitingRate = tierCfg.get("perMinWaiting");
//
//        BigDecimal distance = BigDecimal.valueOf(req.getDistance());
//        BigDecimal eta = BigDecimal.valueOf(req.getEtaMinutes());
//
//        BigDecimal fare = base.add(perKm.multiply(distance))
//                .add(waitingRate.multiply(eta));
//
//        // One-way premium (if no return stops)
//        if (fareRuleService.isOneWay(req)) {
//            fare = fare.multiply(BigDecimal.valueOf(1.25)); // +25%
//        }
//
//        // Long-trip premium
//        if (distance.compareTo(BigDecimal.valueOf(300)) > 0) {
//            fare = fare.multiply(BigDecimal.valueOf(1.10));
//        }
//
//        return fare.setScale(2, RoundingMode.HALF_UP);
//    }
//
//    @Override
//    public String getTripType() { return "outstation"; }
//}


package com.karrman.rider.fare.impl;

import com.karrman.rider.domain.SearchRequest;
import com.karrman.rider.fare.FareCalculator;
import com.karrman.rider.fare.rules.FareRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@RequiredArgsConstructor
public class OutstationFareCalculator implements FareCalculator {

    private final FareRuleService fareRuleService;

    @Override
    public BigDecimal calculateFare(SearchRequest req) {
        var cfg = fareRuleService.getTierConfig("outstation", "Sedan");
        BigDecimal base = cfg.get("base");
        BigDecimal perKm = cfg.get("perKm");
        BigDecimal waitingRate = cfg.get("perMinWaiting");
        BigDecimal eta = BigDecimal.valueOf(req.getEtaMinutes());

        BigDecimal distance = BigDecimal.valueOf(
                req.isRoundTrip() && req.getTotalDistance() != null
                        ? req.getTotalDistance()
                        : req.getDistance()
        );

        BigDecimal fare = base.add(perKm.multiply(distance))
                .add(waitingRate.multiply(eta));

        // Apply one-way premium or round-trip discount
        if (req.isRoundTrip()) {
            fare = fare.multiply(fareRuleService.getRoundTripDiscount(req.getTripType()));
        } else if (fareRuleService.isOneWay(req)) {
            fare = fare.multiply(fareRuleService.getOneWayPremium(req.getTripType()));
        }

        // Long trip premium (e.g. >300 km)
        if (distance.compareTo(BigDecimal.valueOf(300)) > 0) {
            fare = fare.multiply(BigDecimal.valueOf(1.10));
        }

        return fare.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getTripType() {
        return "outstation";
    }
}
