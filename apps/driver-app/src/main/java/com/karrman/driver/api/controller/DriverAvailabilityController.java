package com.karrman.driver.api.controller;

import com.karrman.driver.api.dto.SetAvailabilityRequest;
import com.karrman.driver.domain.DriverAvailability;
import com.karrman.driver.service.AvailabilityService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/driver/availability")
public class DriverAvailabilityController {

    private final AvailabilityService service;

    public DriverAvailabilityController(AvailabilityService service) {
        this.service = service;
    }

    @PostMapping("/set")
    public ResponseEntity<DriverAvailability> set(@Valid @RequestBody SetAvailabilityRequest req) {
        return ResponseEntity.ok(service.set(req));
    }

    @GetMapping("/{driverId}")
    public ResponseEntity<DriverAvailability> get(@PathVariable UUID driverId) {
        return ResponseEntity.ok(service.get(driverId));
    }
}
