package com.karrman.rider.api.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record LiveLocationView(
        UUID tripId,
        double lat,
        double lon,
        double speedKmph,
        double headingDeg,
        OffsetDateTime timestamp
) {}
