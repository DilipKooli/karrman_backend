package com.karrman.driver.api.controller;

import com.karrman.driver.api.dto.*;
import com.karrman.driver.domain.TripTransaction;
import com.karrman.driver.service.TripService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/driver/ride")
@Tag(name = "Driver Ride", description = "Driver ride lifecycle endpoints")
public class DriverRideController {

    private static final Logger log = LoggerFactory.getLogger(DriverRideController.class);
    private final TripService service;

    public DriverRideController(TripService service) {
        this.service = service;
    }

    /**
     * ✅ Initialize a trip (called from Rider-App after booking confirmed)
     * POST /driver/ride/init
     */
    @PostMapping("/init")
    @Operation(summary = "Initialize ride", description = "Initializes a trip for a confirmed booking")
    public ResponseEntity<TripTransaction> initRide(@RequestBody InitRideRequest body) {
        log.info("🎯 Init ride for bookingId={}, driverId={}", body.bookingId(), body.driverId());
        TripTransaction tx = service.init(body);
        return ResponseEntity.status(HttpStatus.CREATED).body(tx);
    }

    /**
     * ✅ Mark trip as STARTED
     * POST /driver/ride/start/{tripId}
     */
    @PostMapping("/start/{tripId}")
    @Operation(summary = "Start ride", description = "Marks the trip as started with initial location")
    public ResponseEntity<TripTransaction> startRide(
            @PathVariable UUID tripId,
            @RequestBody StartRideRequest body
    ) {
        log.info("▶️ Starting tripId={} with startLat={}, startLon={}",
                tripId, body.startLat(), body.startLon());
        TripTransaction tx = service.start(tripId, body);
        return ResponseEntity.ok(tx);
    }

    /**
     * ✅ Mark trip as ENDED
     * POST /driver/ride/end/{tripId}
     */
    @PostMapping("/end/{tripId}")
    @Operation(summary = "End ride", description = "Ends the trip with final location and distance")
    public ResponseEntity<TripTransaction> endRide(
            @PathVariable UUID tripId,
            @RequestBody EndRideRequest body
    ) {
        log.info("⏹️ Ending tripId={} at endLat={}, endLon={}, distance={}",
                tripId, body.endLat(), body.endLon(), body.distanceMeters());
        TripTransaction tx = service.end(tripId, body);
        return ResponseEntity.ok(tx);
    }

    /**
     * ✅ Cancel trip by booking ID
     * POST /driver/ride/cancel/{bookingId}
     */
    @PostMapping("/cancel/{bookingId}")
    @Operation(summary = "Cancel ride", description = "Cancels the active trip for a booking")
    public ResponseEntity<Void> cancelRide(@PathVariable UUID bookingId) {
        log.warn("🚫 Cancelling trip for bookingId={}", bookingId);
        service.cancelByBookingId(bookingId);
        return ResponseEntity.noContent().build();
    }

    /**
     * ✅ Retrieve trip details
     * GET /driver/ride/{tripId}
     */
    @GetMapping("/{tripId}")
    @Operation(summary = "Get trip", description = "Retrieves trip details by id")
    public ResponseEntity<TripTransaction> getTrip(@PathVariable UUID tripId) {
        log.info("🔍 Fetching trip details for tripId={}", tripId);
        TripTransaction tx = service.get(tripId);
        return ResponseEntity.ok(tx);
    }
}
