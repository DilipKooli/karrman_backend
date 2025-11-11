package com.karrman.rider.service;

import com.karrman.rider.domain.Estimate;
import com.karrman.rider.domain.SearchRequest;
import com.karrman.rider.repository.EstimateRepository;
import com.karrman.rider.repository.SearchRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
public class EstimateService {

    private final EstimateRepository estimateRepository;
    private final SearchRequestRepository searchRequestRepository;

    public EstimateService(EstimateRepository estimateRepository, SearchRequestRepository searchRequestRepository) {
        this.estimateRepository = estimateRepository;
        this.searchRequestRepository = searchRequestRepository;
    }

    @Transactional
    public List<Estimate> generateEstimates(UUID searchId) {
        SearchRequest req = searchRequestRepository.findById(searchId)
                .orElseThrow(() -> new RuntimeException("Search request not found: " + searchId));

        List<Estimate> estimates = new ArrayList<>();

        // Simulate dynamic offers (like BPP/Beckn)
        for (String tier : List.of("Mini", "Sedan", "SUV")) {
            Estimate e = new Estimate();
            e.setRequest(req);
            e.setEstimatedFare(BigDecimal.valueOf(80 + Math.random() * 100));
            e.setEstimatedDistance(req.getDistance());
            e.setEstimatedDuration((int) (req.getDistance() * 4)); // 4 mins/km
            e.setProviderId(UUID.randomUUID().toString());
            e.setProviderName("Navachetana Mobility");
            e.setVehicleType(tier);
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
}
