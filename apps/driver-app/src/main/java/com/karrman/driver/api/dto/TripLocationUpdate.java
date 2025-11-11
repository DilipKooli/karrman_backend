package com.karrman.driver.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import java.util.UUID;

public record TripLocationUpdate(
        @NotNull UUID tripId,
        @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0") @NotNull Double lat,
        @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0") @NotNull Double lon,
        // Optional telemetry (nullable)
        Double speedKmph,
        Double headingDeg
) {}
