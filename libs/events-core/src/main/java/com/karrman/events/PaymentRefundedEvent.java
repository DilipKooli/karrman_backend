package com.karrman.events;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentRefundedEvent(
        UUID paymentId,
        UUID bookingId,
        long amountMinor,
        String reason,
        OffsetDateTime refundedAt
) { }
