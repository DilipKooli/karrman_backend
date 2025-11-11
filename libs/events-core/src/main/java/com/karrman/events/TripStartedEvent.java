// TripStartedEvent.java
package com.karrman.events;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TripStartedEvent(
        UUID tripId,
        UUID bookingId,
        UUID riderId,
        String providerId,
        Double startLat,
        Double startLon,
        OffsetDateTime startTime
) implements TripEvent {}
