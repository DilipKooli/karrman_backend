package com.karrman.driver.api.controller;

import com.karrman.driver.api.dto.RegisterVehicleRequest;
import com.karrman.driver.api.dto.UpdateVehicleRequest;
import com.karrman.driver.domain.Vehicle;
import com.karrman.driver.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/driver/vehicle")
public class VehicleController {

    private final VehicleService service;

    public VehicleController(VehicleService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public ResponseEntity<Vehicle> register(@Valid @RequestBody RegisterVehicleRequest req) {
        return ResponseEntity.ok(service.register(req));
    }

    @GetMapping("/{vehicleId}")
    public ResponseEntity<Vehicle> get(@PathVariable UUID vehicleId) {
        return ResponseEntity.ok(service.get(vehicleId));
    }

    @GetMapping("/by-driver/{driverId}")
    public ResponseEntity<List<Vehicle>> listByDriver(@PathVariable UUID driverId) {
        return ResponseEntity.ok(service.listByDriver(driverId));
    }

    @PatchMapping("/{vehicleId}")
    public ResponseEntity<Vehicle> update(@PathVariable UUID vehicleId,
                                          @Valid @RequestBody UpdateVehicleRequest req) {
        return ResponseEntity.ok(service.update(vehicleId, req));
    }

    @DeleteMapping("/{vehicleId}")
    public ResponseEntity<Void> delete(@PathVariable UUID vehicleId) {
        service.delete(vehicleId);
        return ResponseEntity.noContent().build();
    }
}
