package com.karrman.driver.api.dto;

import jakarta.validation.constraints.NotNull;

public record StartRideRequest(
        @NotNull Double startLat,
        @NotNull Double startLon
) {}
