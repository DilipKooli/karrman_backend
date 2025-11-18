package com.karrman.rider.api.controller;

import com.karrman.rider.domain.Rider;
import com.karrman.rider.repository.RiderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/rider")
@Tag(name = "Rider", description = "Rider profile operations")
public class RiderController {

    private final RiderRepository riderRepository;

    public RiderController(RiderRepository riderRepository) {
        this.riderRepository = riderRepository;
    }

    @PostMapping("/create")
    @Operation(summary = "Create rider", description = "Creates a new rider profile")
    public ResponseEntity<?> createRider(@RequestBody Map<String, String> req) {
        String phoneNumber = req.getOrDefault("mobileNumber", "9999999999");

        // ✅ Check if rider with this phone number already exists
        Optional<Rider> existing = riderRepository.findByPhoneNumber(phoneNumber);
        if (existing.isPresent()) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "User already exists with this number"));
        }

        Rider r = new Rider();
        r.setName(req.getOrDefault("name", "Test Rider"));
        r.setPhoneNumber(phoneNumber);
//        r.setEmail(req.getOrDefault("email", "test@example.com"));
        riderRepository.save(r);

        return ResponseEntity.ok(Map.of("riderId", r.getId(), "name", r.getName()));
    }

    @GetMapping("/{riderId}")
    @Operation(summary = "Get rider", description = "Retrieves rider by id")
    public ResponseEntity<?> getRider(@PathVariable UUID riderId) {
        return riderRepository.findById(riderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
