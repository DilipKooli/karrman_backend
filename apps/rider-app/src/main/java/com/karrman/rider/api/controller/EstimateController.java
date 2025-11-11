package com.karrman.rider.api.controller;

import com.karrman.rider.domain.Estimate;
import com.karrman.rider.service.EstimateService;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/estimate")
@Tag(name = "Estimates", description = "Estimate selection and retrieval")
public class EstimateController {

    private final EstimateService estimateService;

    public EstimateController(EstimateService estimateService) {
        this.estimateService = estimateService;
    }

    @PostMapping("/{riderId}/{searchId}/select")
    @Operation(summary = "Generate estimates", description = "Generates provider estimates for a search")
    public ResponseEntity<?> selectEstimates(@PathVariable UUID riderId, @PathVariable UUID searchId) {
        List<Estimate> estimates = estimateService.generateEstimates(searchId);
        return ResponseEntity.ok(Map.of(
                "searchId", searchId,
                "count", estimates.size(),
                "offers", estimates
        ));
    }

    @GetMapping("/{searchId}/quotes")
    @Operation(summary = "Get quotes for search", description = "Retrieves all generated estimates/quotes for a search")
    public ResponseEntity<?> getQuotes(@PathVariable UUID searchId) {
        List<Estimate> estimates = estimateService.getEstimatesBySearchId(searchId);
        return ResponseEntity.ok(Map.of(
                "searchId", searchId,
                "quotes", estimates
        ));
    }

    @GetMapping("/{estimateId}/result")
    @Operation(summary = "Get estimate result", description = "Retrieves a specific estimate result")
    public ResponseEntity<?> getEstimateResult(@PathVariable UUID estimateId) {
        Estimate estimate = estimateService.getEstimateById(estimateId);
        return ResponseEntity.ok(Map.of(
                "estimateId", estimateId,
                "provider", estimate.getProviderName(),
                "fare", estimate.getEstimatedFare(),
                "vehicleType", estimate.getVehicleType()
        ));
    }
}
