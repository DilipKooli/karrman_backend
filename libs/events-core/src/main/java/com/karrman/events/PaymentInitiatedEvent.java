package com.karrman.events;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentInitiatedEvent(
        UUID paymentId,
        UUID bookingId,
        long amountMinor,
        String currency,
        String provider,
        String mode,
        OffsetDateTime createdAt
) { }
