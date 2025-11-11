package com.karrman.rider.api.controller;

import com.karrman.rider.domain.SearchRequest;
import com.karrman.rider.service.SearchService;
import org.springframework.data.redis.core.StringRedisTemplate;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

/**
 * Mimics /rideSearch flow of Rider App (Haskell backend)
 * -----------------------------------------------------
 * POST /rideSearch
 * Request: {
 *   "riderId": "uuid",
 *   "from": "Majestic, Bangalore",
 *   "to": "Koramangala, Bangalore",
 *   "fromLat": 12.9716,
 *   "fromLon": 77.5946,
 *   "toLat": 12.9352,
 *   "toLon": 77.6245,
 *   "distance": 10.5
 * }
 * Response: { "searchId": "...", "searchExpiry": "...", "routeInfo": {...} }
 */
@RestController
@RequestMapping("/rideSearch")
@Tag(name = "Ride Search", description = "Create and check status of ride searches")
public class SearchController {

    private final SearchService searchService;
    private final StringRedisTemplate redisTemplate;

    public SearchController(SearchService searchService, StringRedisTemplate redisTemplate) {
        this.searchService = searchService;
        this.redisTemplate = redisTemplate;
    }

    @PostMapping
    @Operation(summary = "Create a ride search", description = "Creates a ride search and caches a short-lived readiness flag in Redis")
    public ResponseEntity<?> createSearch(@RequestBody Map<String, Object> body) {
        try {
            UUID riderId = UUID.fromString((String) body.get("riderId"));
            String from = (String) body.get("fromLocation");
            String to = (String) body.get("toLocation");
            Double fromLat = ((Number) body.get("fromLat")).doubleValue();
            Double fromLon = ((Number) body.get("fromLon")).doubleValue();
            Double toLat = ((Number) body.get("toLat")).doubleValue();
            Double toLon = ((Number) body.get("toLon")).doubleValue();
            Double distance = body.get("distance") != null ? ((Number) body.get("distance")).doubleValue() : 0.0;

            SearchRequest sr = searchService.createSearch(riderId, from, to, fromLat, fromLon, toLat, toLon, distance);

            // Store a short-lived cache key (simulate “all routes loaded”)
            String cacheKey = "SearchRoutesLoaded:" + sr.getId();
            redisTemplate.opsForValue().set(cacheKey, "true", Duration.ofMinutes(10));

            return ResponseEntity.ok(Map.of(
                    "searchId", sr.getId(),
                    "searchExpiry", sr.getValidTill(),
                    "routeInfo", Map.of("distanceKm", sr.getDistance(), "from", sr.getFromLocation(), "to", sr.getToLocation())
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{searchId}/status")
    @Operation(summary = "Get search status", description = "Checks if routes are loaded for a given searchId")
    public ResponseEntity<?> checkSearchStatus(@PathVariable UUID searchId) {
        String cacheKey = "SearchRoutesLoaded:" + searchId;
        String cached = redisTemplate.opsForValue().get(cacheKey);

        return ResponseEntity.ok(Map.of(
                "searchId", searchId,
                "isRoutesLoaded", cached != null,
                "cachedValue", cached
        ));
    }
}
