package com.karrman.driver.api.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SetAvailabilityRequest(
        @NotNull UUID driverId,
        Boolean active,
        Double lat,
        Double lon
) {}
