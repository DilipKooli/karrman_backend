package com.karrman.events;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TripCreatedEvent(
        UUID tripId,
        UUID bookingId,
        UUID riderId,
        String providerId,
        String routeCode,
        OffsetDateTime createdAt
) implements TripEvent {}
