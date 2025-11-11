package com.karrman.driver.api.controller;

import com.karrman.driver.domain.TripTransaction;
import com.karrman.driver.service.TripTransactionService;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/driver/trip")
@Tag(name = "Trip Admin", description = "Trip admin endpoints")
public class TripController {
    private final TripTransactionService service;

    public TripController(TripTransactionService service) {
        this.service = service;
    }

    @GetMapping("/all")
    @Operation(summary = "List all trips", description = "Lists all trips (admin/debug)")
    public List<TripTransaction> getAllTrips() {
        return service.getAllTrips();
    }
}
