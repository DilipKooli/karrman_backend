package com.karrman.events;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentFailedEvent(
        UUID paymentId,
        UUID bookingId,
        String reason,
        OffsetDateTime failedAt
) { }
