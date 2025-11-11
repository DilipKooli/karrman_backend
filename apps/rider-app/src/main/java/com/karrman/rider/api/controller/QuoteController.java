package com.karrman.rider.api.controller;

import com.karrman.rider.domain.Quote;
import com.karrman.rider.domain.SearchRequest;
import com.karrman.rider.repository.QuoteRepository;
import com.karrman.rider.repository.SearchRequestRepository;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/quote")
@Tag(name = "Quotes", description = "Quote creation and retrieval")
public class QuoteController {

    private final QuoteRepository quoteRepository;
    private final SearchRequestRepository searchRequestRepository;

    public QuoteController(QuoteRepository quoteRepository,
                           SearchRequestRepository searchRequestRepository) {
        this.quoteRepository = quoteRepository;
        this.searchRequestRepository = searchRequestRepository;
    }

    @PostMapping
    @Operation(summary = "Create quote", description = "Creates a quote for a given search request")
    public ResponseEntity<?> createQuote(@RequestBody Map<String, Object> payload) {
        try {
            UUID requestId = UUID.fromString((String) payload.get("requestId"));
            SearchRequest request = searchRequestRepository.findById(requestId)
                    .orElseThrow(() -> new RuntimeException("SearchRequest not found"));

            Quote quote = new Quote();
            quote.setRequest(request);
            quote.setEstimatedFare(new BigDecimal(payload.get("estimatedFare").toString()));
            quote.setVehicleServiceTierType((String) payload.get("vehicleServiceTierType"));
            quote.setProviderId((String) payload.get("providerId"));
            quote.setProviderName((String) payload.get("providerName"));
            quote.setValidTill(Instant.now().plusSeconds(600));
            quote.setCreatedAt(Instant.now());

            quoteRepository.save(quote);
            return ResponseEntity.ok(Map.of(
                    "message", "Quote created successfully",
                    "quoteId", quote.getId(),
                    "provider", quote.getProviderName(),
                    "fare", quote.getEstimatedFare()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get quote", description = "Retrieves a quote by id")
    public ResponseEntity<?> getQuote(@PathVariable UUID id) {
        return quoteRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
