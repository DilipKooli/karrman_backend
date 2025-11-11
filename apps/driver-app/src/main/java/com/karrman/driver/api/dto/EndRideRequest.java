package com.karrman.driver.api.dto;

import jakarta.validation.constraints.NotNull;

public record EndRideRequest(
        @NotNull Double endLat,
        @NotNull Double endLon,
        Integer distanceMeters,
        Long fareAmountMinor,
        String currency
) {}
