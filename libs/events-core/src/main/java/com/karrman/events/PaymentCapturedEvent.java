package com.karrman.events;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentCapturedEvent(
        UUID paymentId,
        UUID bookingId,
        long amountMinor,
        String currency,
        OffsetDateTime capturedAt
) { }
