package com.karrman.driver.api.controller;

import com.karrman.driver.api.dto.RegisterDriverRequest;
import com.karrman.driver.api.dto.UpdateDriverStatusRequest;
import com.karrman.driver.domain.Driver;
import com.karrman.driver.service.DriverService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Validated
@RestController
@RequestMapping("/driver")
public class DriverController {
    private final DriverService service;
    System.Logger logger = System.getLogger("DriverController");
    System.Logger.Level logLevel = System.Logger.Level.DEBUG;

    public DriverController(DriverService service) { this.service = service; }

    @PostMapping("/register")
    public ResponseEntity<Driver> register(@Valid @RequestBody RegisterDriverRequest req) {

        return ResponseEntity.ok(service.register(req));
    }

    @GetMapping("/{driverId}")
    public ResponseEntity<Driver> get(@PathVariable UUID driverId) {
        return ResponseEntity.ok(service.get(driverId));
    }

    @PatchMapping("/{driverId}/status")
    public ResponseEntity<Driver> updateStatus(@PathVariable UUID driverId,
                                               @Valid @RequestBody UpdateDriverStatusRequest req) {
        return ResponseEntity.ok(service.updateStatus(driverId, req));
    }
}
