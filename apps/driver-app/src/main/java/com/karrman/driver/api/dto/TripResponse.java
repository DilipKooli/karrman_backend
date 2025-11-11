package com.karrman.driver.api.dto;

import com.karrman.driver.enums.TripStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TripResponse(
        UUID id,
        UUID bookingId,
        UUID riderId,
        UUID driverId,
        UUID vehicleId,
        String routeCode,
        TripStatus status,
        OffsetDateTime startTime,
        OffsetDateTime endTime,
        Double startLat,
        Double startLon,
        Double endLat,
        Double endLon,
        Integer distanceMeters,
        Long fareAmountMinor,
        String currency,
        String providerId
) {}
