package com.karrman.rider.api.controller;

import com.karrman.rider.domain.Ride;
import com.karrman.rider.service.RideService;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/ride")
@Tag(name = "Ride", description = "Ride lifecycle operations")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    @PostMapping("/start/{bookingId}")
    @Operation(summary = "Start ride", description = "Marks ride start and captures start location")
    public ResponseEntity<Map<String, Object>> startRide(
            @PathVariable UUID bookingId,
            @RequestParam Double startLat,
            @RequestParam Double startLon) {

        Ride ride = rideService.startRide(bookingId, startLat, startLon);
        return ResponseEntity.ok(Map.of(
                "rideId", ride.getId(),
                "status", ride.getStatus(),
                "startLat", ride.getStartLat(),
                "startLon", ride.getStartLon()
        ));
    }

    @PostMapping("/end/{rideId}")
    @Operation(summary = "End ride", description = "Marks ride end and computes fare/distance")
    public ResponseEntity<Map<String, Object>> endRide(
            @PathVariable UUID rideId,
            @RequestParam Double endLat,
            @RequestParam Double endLon,
            @RequestParam BigDecimal fare,
            @RequestParam Double distance) {

        Ride ride = rideService.endRide(rideId, endLat, endLon, fare, distance);
        return ResponseEntity.ok(Map.of(
                "rideId", ride.getId(),
                "status", ride.getStatus(),
                "fare", ride.getFare(),
                "distance", ride.getTraveledDistance()
        ));
    }

    @GetMapping("/{rideId}")
    @Operation(summary = "Get ride", description = "Retrieves ride details by id")
    public ResponseEntity<Ride> getRide(@PathVariable UUID rideId) {
        return ResponseEntity.ok(rideService.getRide(rideId));
    }
}
