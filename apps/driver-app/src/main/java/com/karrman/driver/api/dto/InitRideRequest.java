package com.karrman.driver.api.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record InitRideRequest(
        @NotNull UUID bookingId,
        @NotNull UUID riderId,
        UUID driverId,
        UUID vehicleId,
        String routeCode,
        String providerId
) {}
