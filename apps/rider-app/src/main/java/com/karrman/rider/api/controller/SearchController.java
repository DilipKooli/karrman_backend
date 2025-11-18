//package com.karrman.rider.api.controller;
//
//import com.karrman.rider.domain.SearchRequest;
//import com.karrman.rider.service.SearchService;
//import org.springframework.data.redis.core.StringRedisTemplate;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.time.Duration;
//import java.util.Map;
//import java.util.UUID;
//
///**
// * Mimics /rideSearch flow of Rider App (Haskell backend)
// * -----------------------------------------------------
// * POST /rideSearch
// * Request: {
// *   "riderId": "uuid",
// *   "from": "Majestic, Bangalore",
// *   "to": "Koramangala, Bangalore",
// *   "fromLat": 12.9716,
// *   "fromLon": 77.5946,
// *   "toLat": 12.9352,
// *   "toLon": 77.6245,
// *   "distance": 10.5
// * }
// * Response: { "searchId": "...", "searchExpiry": "...", "routeInfo": {...} }
// */
//@RestController
//@RequestMapping("/rideSearch")
//@Tag(name = "Ride Search", description = "Create and check status of ride searches")
//public class SearchController {
//
//    private final SearchService searchService;
//    private final StringRedisTemplate redisTemplate;
//
//    public SearchController(SearchService searchService, StringRedisTemplate redisTemplate) {
//        this.searchService = searchService;
//        this.redisTemplate = redisTemplate;
//    }
//
//    @PostMapping
//    @Operation(summary = "Create a ride search", description = "Creates a ride search and caches a short-lived readiness flag in Redis")
//    public ResponseEntity<?> createSearch(@RequestBody Map<String, Object> body) {
//        try {
//            UUID riderId = UUID.fromString((String) body.get("riderId"));
//            String from = (String) body.get("fromLocation");
//            String to = (String) body.get("toLocation");
//            Double fromLat = ((Number) body.get("fromLat")).doubleValue();
//            Double fromLon = ((Number) body.get("fromLon")).doubleValue();
//            Double toLat = ((Number) body.get("toLat")).doubleValue();
//            Double toLon = ((Number) body.get("toLon")).doubleValue();
//            Double distance = body.get("distance") != null ? ((Number) body.get("distance")).doubleValue() : 0.0;
//
//            SearchRequest sr = searchService.createSearch(riderId, from, to, fromLat, fromLon, toLat, toLon, distance);
//
//            // Store a short-lived cache key (simulate “all routes loaded”)
//            String cacheKey = "SearchRoutesLoaded:" + sr.getId();
//            redisTemplate.opsForValue().set(cacheKey, "true", Duration.ofMinutes(10));
//
//            return ResponseEntity.ok(Map.of(
//                    "searchId", sr.getId(),
//                    "searchExpiry", sr.getValidTill(),
//                    "routeInfo", Map.of("distanceKm", sr.getDistance(), "from", sr.getFromLocation(), "to", sr.getToLocation())
//            ));
//        } catch (Exception e) {
//            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
//        }
//    }
//
//    @GetMapping("/{searchId}/status")
//    @Operation(summary = "Get search status", description = "Checks if routes are loaded for a given searchId")
//    public ResponseEntity<?> checkSearchStatus(@PathVariable UUID searchId) {
//        String cacheKey = "SearchRoutesLoaded:" + searchId;
//        String cached = redisTemplate.opsForValue().get(cacheKey);
//
//        return ResponseEntity.ok(Map.of(
//                "searchId", searchId,
//                "isRoutesLoaded", cached != null,
//                "cachedValue", cached
//        ));
//    }
//}


//
//package com.karrman.rider.api.controller;
//
//import com.karrman.rider.api.dto.RideSearchRequestDto;
//import com.karrman.rider.api.dto.RideSearchResponseDto;
//import com.karrman.rider.domain.SearchRequest;
//import com.karrman.rider.service.SearchService;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import jakarta.validation.Valid;
//import org.springframework.data.redis.core.StringRedisTemplate;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.time.Duration;
//import java.time.Instant;
//import java.util.Map;
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/rideSearch")
//@Tag(name = "Ride Search", description = "Create and check status of ride searches")
//public class SearchController {
//
//    private final SearchService searchService;
//    private final StringRedisTemplate redisTemplate;
//
//    public SearchController(SearchService searchService, StringRedisTemplate redisTemplate) {
//        this.searchService = searchService;
//        this.redisTemplate = redisTemplate;
//    }
//
//    // ✅ New, typed entrypoint (keeps the same URL, supports both old & new payloads thanks to @JsonAlias)
//    @PostMapping
//    @Operation(summary = "Create a ride search", description = "Creates a ride search; supports regular/airport/outstation and optional scheduling")
//    public ResponseEntity<RideSearchResponseDto> createSearch(@Valid @RequestBody RideSearchRequestDto body) {
//
//        // Business validations
//        if ("airport".equals(body.tripType()) && body.airportOption() == null) {
//            return ResponseEntity.badRequest().body(null);
//        }
//        if ("outstation".equals(body.tripType()) && (body.stops() == null || body.stops().isEmpty())) {
//            return ResponseEntity.badRequest().body(null);
//        }
//        if (body.scheduledAt() != null && body.scheduledAt().isBefore(Instant.now())) {
//            return ResponseEntity.badRequest().body(null);
//        }
//
//        SearchRequest sr = searchService.createSearch(body);
//
//        // Short-lived cache (simulate “routes loaded” gate)
//        String cacheKey = "SearchRoutesLoaded:" + sr.getId();
//        redisTemplate.opsForValue().set(cacheKey, "true", Duration.ofMinutes(10));
//
//        var resp = RideSearchResponseDto.builder()
//                .searchId(sr.getId())
//                .searchExpiry(sr.getValidTill())
//                .routeInfo(Map.of(
//                        "distanceKm", sr.getDistance(),
//                        "from", sr.getFromLocation(),
//                        "to", sr.getToLocation()
//                ))
//                .build();
//
//        return ResponseEntity.ok(resp);
//    }
//
//    // ✅ Status (unchanged)
//    @GetMapping("/{searchId}/status")
//    @Operation(summary = "Get search status", description = "Checks if routes are loaded for a given searchId")
//    public ResponseEntity<?> checkSearchStatus(@PathVariable UUID searchId) {
//        String cacheKey = "SearchRoutesLoaded:" + searchId;
//        String cached = redisTemplate.opsForValue().get(cacheKey);
//
//        return ResponseEntity.ok(Map.of(
//                "searchId", searchId,
//                "isRoutesLoaded", cached != null,
//                "cachedValue", cached
//        ));
//    }
//}

package com.karrman.rider.api.controller;

import com.karrman.rider.domain.SearchRequest;
import com.karrman.rider.api.dto.RouteInfoDto;
import com.karrman.rider.api.dto.SearchResponseDto;
import com.karrman.rider.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/rideSearch")
@Tag(name = "Ride Search", description = "Create and check status of ride searches (supports round-trip, airport, and scheduled rides)")
public class SearchController {

    private final SearchService searchService;
    private final StringRedisTemplate redisTemplate;

    public SearchController(SearchService searchService, StringRedisTemplate redisTemplate) {
        this.searchService = searchService;
        this.redisTemplate = redisTemplate;
    }

    @PostMapping
    @Operation(summary = "Create a new ride search", description = "Handles round-trip, airport, and scheduled ride creation.")
    public ResponseEntity<SearchResponseDto> createSearch(@RequestBody Map<String, Object> body) {
        UUID riderId = UUID.fromString((String) body.get("riderId"));
        String from = (String) body.get("fromLocation");
        String to = (String) body.get("toLocation");
        Double fromLat = ((Number) body.get("fromLat")).doubleValue();
        Double fromLon = ((Number) body.get("fromLon")).doubleValue();
        Double toLat = ((Number) body.get("toLat")).doubleValue();
        Double toLon = ((Number) body.get("toLon")).doubleValue();
        Double distance = body.get("distance") != null ? ((Number) body.get("distance")).doubleValue() : 0.0;

        String tripType = (String) body.getOrDefault("tripType", "regular");
        Instant scheduledAt = body.get("scheduledAt") != null ? Instant.parse((String) body.get("scheduledAt")) : null;
        Integer etaMinutes = body.get("etaMinutes") != null ? ((Number) body.get("etaMinutes")).intValue() : null;
        boolean isRoundTrip = body.get("isRoundTrip") != null && (Boolean) body.get("isRoundTrip");
        Double totalDistance = body.get("totalDistance") != null ? ((Number) body.get("totalDistance")).doubleValue() : null;
        String airportOption = (String) body.getOrDefault("airportOption", null);

        SearchRequest sr = searchService.createSearch(
                riderId, from, to,
                fromLat, fromLon, toLat, toLon,
                distance, tripType, scheduledAt, etaMinutes,
                isRoundTrip, totalDistance, airportOption
        );

        // Cache readiness flag
        redisTemplate.opsForValue().set("SearchRoutesLoaded:" + sr.getId(), "true", Duration.ofMinutes(10));

        // Construct DTO response
        RouteInfoDto routeInfo = RouteInfoDto.builder()
                .distanceKm(sr.getDistance())
                .from(sr.getFromLocation())
                .to(sr.getToLocation())
                .build();

        SearchResponseDto response = SearchResponseDto.builder()
                .searchId(sr.getId())
                .tripType(sr.getTripType())
                .isRoundTrip(sr.isRoundTrip())
                .scheduledAt(sr.getScheduledAt())
                .searchExpiry(sr.getValidTill())
                .routeInfo(routeInfo)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{searchId}/status")
    @Operation(summary = "Get search status", description = "Checks Redis to confirm if routes are ready for the given searchId.")
    public ResponseEntity<Map<String, Object>> checkSearchStatus(@PathVariable UUID searchId) {
        String cacheKey = "SearchRoutesLoaded:" + searchId;
        String cached = redisTemplate.opsForValue().get(cacheKey);

        return ResponseEntity.ok(Map.of(
                "searchId", searchId,
                "isRoutesLoaded", cached != null,
                "cachedValue", cached
        ));
    }
}
