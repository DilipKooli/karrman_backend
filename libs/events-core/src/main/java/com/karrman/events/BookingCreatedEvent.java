package com.karrman.events;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Shared event emitted when a Booking is created in Rider app.
 * Consumed by Driver app.
 */
public record BookingCreatedEvent(
        UUID bookingId,
        UUID riderId,
        String providerId,
        String providerName,
        BigDecimal fare,
        String currency,
        Double fromLat,
        Double fromLon,
        Double toLat,
        Double toLon,
        OffsetDateTime createdAt
) {}
