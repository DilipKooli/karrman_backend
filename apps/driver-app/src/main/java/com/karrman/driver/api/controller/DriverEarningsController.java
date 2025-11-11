package com.karrman.driver.api.controller;

import com.karrman.driver.api.dto.EarningsResponse;
import com.karrman.driver.service.EarningsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/driver")
public class DriverEarningsController {

    private final EarningsService service;

    public DriverEarningsController(EarningsService service) { this.service = service; }

    @GetMapping("/{driverId}/earnings")
    public ResponseEntity<EarningsResponse> earnings(
            @PathVariable UUID driverId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to,
            @RequestParam(required = false) String currency
    ) {
        return ResponseEntity.ok(service.summary(driverId, from, to, currency));
    }
}
