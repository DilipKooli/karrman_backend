// TripEndedEvent.java
package com.karrman.events;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TripEndedEvent(
        UUID tripId,
        UUID bookingId,
        UUID riderId,
        String providerId,
        Integer distanceMeters,
        Long fareAmountMinor,
        String currency,
        OffsetDateTime endTime
) implements TripEvent {}
