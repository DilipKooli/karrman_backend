// TripCancelledEvent.java
package com.karrman.events;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TripCancelledEvent(
        UUID tripId,
        UUID bookingId,
        UUID riderId,
        String providerId,
        String reason,
        OffsetDateTime cancelledAt
) implements TripEvent {}
