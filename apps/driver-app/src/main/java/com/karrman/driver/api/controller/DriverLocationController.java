package com.karrman.driver.api.controller;

import com.karrman.driver.api.dto.TripLocationUpdate;
import com.karrman.driver.service.TripTrackingService;
import jakarta.validation.Valid;
import org.slf4j.*;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/driver/ride")
@Tag(name = "Driver Location", description = "Driver location updates")
public class DriverLocationController {
    private static final Logger log = LoggerFactory.getLogger(DriverLocationController.class);
    private final TripTrackingService trackingService;

    public DriverLocationController(TripTrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @PostMapping("/location")
    @Operation(summary = "Update location", description = "Posts a location update for the driver on a trip")
    public ResponseEntity<Void> updateLocation(@Valid @RequestBody TripLocationUpdate req) {
        log.info("Driver location update tripId={} lat={} lon={}", req.tripId(), req.lat(), req.lon());
        trackingService.updateDriverLocation(req);
        return ResponseEntity.ok().build();
    }
}
