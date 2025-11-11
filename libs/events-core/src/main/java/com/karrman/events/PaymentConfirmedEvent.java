package com.karrman.events;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentConfirmedEvent(
        UUID paymentId,
        UUID bookingId,
        String methodType,
        String providerPaymentId,
        OffsetDateTime confirmedAt
) { }
