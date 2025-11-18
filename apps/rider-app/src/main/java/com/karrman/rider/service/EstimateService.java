//package com.karrman.rider.service;
//
//import com.karrman.rider.domain.Estimate;
//import com.karrman.rider.domain.SearchRequest;
//import com.karrman.rider.repository.EstimateRepository;
//import com.karrman.rider.repository.SearchRequestRepository;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.time.Instant;
//import java.util.*;
//
//@Service
//public class EstimateService {
//
//    private final EstimateRepository estimateRepository;
//    private final SearchRequestRepository searchRequestRepository;
//
//    public EstimateService(EstimateRepository estimateRepository, SearchRequestRepository searchRequestRepository) {
//        this.estimateRepository = estimateRepository;
//        this.searchRequestRepository = searchRequestRepository;
//    }
//
//    @Transactional
//    public List<Estimate> generateEstimates(UUID searchId) {
//        SearchRequest req = searchRequestRepository.findById(searchId)
//                .orElseThrow(() -> new RuntimeException("Search request not found: " + searchId));
//
//        List<Estimate> estimates = new ArrayList<>();
//
//        // Simulate dynamic offers (like BPP/Beckn)
//        for (String tier : List.of("Mini", "Sedan", "SUV")) {
//            Estimate e = new Estimate();
//            e.setRequest(req);
//            e.setEstimatedFare(BigDecimal.valueOf(80 + Math.random() * 100));
//            e.setEstimatedDistance(req.getDistance());
//            e.setEstimatedDuration((int) (req.getDistance() * 4)); // 4 mins/km
//            e.setProviderId(UUID.randomUUID().toString());
//            e.setProviderName("Navachetana Mobility");
//            e.setVehicleType(tier);
//            e.setValidTill(Instant.now().plusSeconds(600));
//            e.setCreatedAt(Instant.now());
//            estimates.add(e);
//        }
//
//        return estimateRepository.saveAll(estimates);
//    }
//
//    public List<Estimate> getEstimatesBySearchId(UUID searchId) {
//        return estimateRepository.findByRequestId(searchId);
//    }
//
//    public Estimate getEstimateById(UUID id) {
//        return estimateRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Estimate not found: " + id));
//    }
//}



package com.karrman.rider.service;

import com.karrman.rider.domain.Estimate;
import com.karrman.rider.domain.SearchRequest;
import com.karrman.rider.fare.FareCalculator;
import com.karrman.rider.fare.FareCalculatorFactory;
import com.karrman.rider.fare.rules.FareRuleService;
import com.karrman.rider.repository.EstimateRepository;
import com.karrman.rider.repository.SearchRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.karrman.rider.dto.FareBreakdownDto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class EstimateService {

    private final EstimateRepository estimateRepository;
    private final SearchRequestRepository searchRequestRepository;
    private final FareCalculatorFactory fareCalculatorFactory;
    private final FareRuleService fareRuleService;
    /**
     * Generates provider fare estimates for a given SearchRequest.
     * Each vehicle tier (Mini, Sedan, SUV) may have slightly different rate configuration.
     * FareCalculator is selected dynamically based on trip_type (regular, airport, outstation).
     */
    @Transactional
    public List<Estimate> generateEstimates(UUID searchId) {
        SearchRequest req = searchRequestRepository.findById(searchId)
                .orElseThrow(() -> new RuntimeException("Search request not found: " + searchId));

        List<String> vehicleTiers = List.of("Mini", "Sedan", "SUV");
        List<Estimate> estimates = new ArrayList<>(vehicleTiers.size());

        FareCalculator calculator = fareCalculatorFactory.resolve(req.getTripType());

        for (String tier : vehicleTiers) {
            BigDecimal fare = calculator.calculateFare(req);

            Estimate e = new Estimate();
            e.setRequest(req);
            e.setEstimatedFare(fare);
            e.setEstimatedDistance(req.getDistance());
            e.setEstimatedDuration(req.getEtaMinutes()); // ETA comes from request body
            e.setProviderId(UUID.randomUUID().toString());
            e.setProviderName("Navachetana Mobility");
            e.setVehicleType(tier);
            e.setCurrency("INR");
            e.setValidTill(Instant.now().plusSeconds(600));
            e.setCreatedAt(Instant.now());
            estimates.add(e);
        }

        return estimateRepository.saveAll(estimates);
    }

    public List<Estimate> getEstimatesBySearchId(UUID searchId) {
        return estimateRepository.findByRequestId(searchId);
    }

    public Estimate getEstimateById(UUID id) {
        return estimateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Estimate not found: " + id));
    }

    @Transactional
    public List<FareBreakdownDto> generateEstimatesWithBreakdown(UUID searchId) {
        SearchRequest req = searchRequestRepository.findById(searchId)
                .orElseThrow(() -> new RuntimeException("Search request not found: " + searchId));

        List<FareBreakdownDto> responses = new ArrayList<>();

        for (String tier : List.of("Mini", "Sedan", "SUV")) {
            var cfg = fareRuleService.getTierConfig(req.getTripType(), tier);
            BigDecimal base = cfg.get("base");
            BigDecimal perKm = cfg.get("perKm");
            BigDecimal perMin = cfg.get("perMin");
            BigDecimal waiting = cfg.get("perMinWaiting");

            BigDecimal distance = BigDecimal.valueOf(
                    req.isRoundTrip() && req.getTotalDistance() != null
                            ? req.getTotalDistance()
                            : req.getDistance()
            );

            BigDecimal eta = BigDecimal.valueOf(req.getEtaMinutes() != null ? req.getEtaMinutes() : 0);
            BigDecimal tripMultiplier = fareRuleService.getTripTypeMultiplier(req.getTripType());
            BigDecimal surge = fareRuleService.computeSurge(req.getFromLat(), req.getFromLon());

            // Fare components
            BigDecimal distanceCost = perKm.multiply(distance);
            BigDecimal timeCost = perMin.multiply(eta);
            BigDecimal waitingCost = waiting.multiply(eta.divide(BigDecimal.valueOf(10), 2, RoundingMode.HALF_UP)); // ~10% waiting assumption

            BigDecimal gross = base.add(distanceCost).add(timeCost).add(waitingCost);

            BigDecimal discount = BigDecimal.ZERO;
            BigDecimal premium = BigDecimal.ZERO;

            if (req.isRoundTrip()) {
                discount = gross.multiply(BigDecimal.ONE.subtract(fareRuleService.getRoundTripDiscount(req.getTripType())));
            } else if (fareRuleService.isOneWay(req)) {
                premium = gross.multiply(fareRuleService.getOneWayPremium(req.getTripType()).subtract(BigDecimal.ONE));
            }

            BigDecimal adjusted = gross.subtract(discount).add(premium);
            BigDecimal finalFare = adjusted.multiply(tripMultiplier).multiply(surge).setScale(2, RoundingMode.HALF_UP);

            responses.add(FareBreakdownDto.builder()
                    .vehicleType(tier)
                    .tripType(req.getTripType())
                    .isRoundTrip(req.isRoundTrip())
                    .baseFare(base)
                    .distanceCost(distanceCost)
                    .timeCost(timeCost)
                    .waitingCost(waitingCost)
                    .discountApplied(discount.negate())
                    .premiumApplied(premium)
                    .surgeMultiplier(surge)
                    .finalFare(finalFare)
                    .currency("INR")
                    .validTill(Instant.now().plusSeconds(600))
                    .build());
        }

        return responses;
    }

}
