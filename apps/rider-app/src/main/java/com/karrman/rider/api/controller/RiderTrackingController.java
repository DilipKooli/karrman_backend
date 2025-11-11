package com.karrman.rider.api.controller;

import com.karrman.rider.api.dto.LiveLocationView;
import com.karrman.rider.service.RiderTrackingService;
import org.slf4j.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/rider/ride")
public class RiderTrackingController {
    private static final Logger log = LoggerFactory.getLogger(RiderTrackingController.class);
    private final RiderTrackingService trackingService;

    public RiderTrackingController(RiderTrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @GetMapping("/tracking/{tripId}")
    public ResponseEntity<LiveLocationView> getLiveLocation(@PathVariable UUID tripId) {
        log.debug("Live tracking requested for tripId={}", tripId);
        return ResponseEntity.ok(trackingService.getLiveLocation(tripId));
    }
}
