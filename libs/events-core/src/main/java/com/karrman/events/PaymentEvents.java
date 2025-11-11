package com.karrman.events;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * ✅ Shared payment lifecycle events (Haskell-compatible).
 * Each event is immutable and serializable through Kafka.
 */
public interface PaymentEvents {

    record PaymentInitiatedEvent(
            UUID bookingId,
            BigDecimal amount,
            String currency,
            String providerId,
            OffsetDateTime createdAt
    ) {}

    record PaymentConfirmedEvent(
            UUID bookingId,
            String paymentReference,
            String mode,
            BigDecimal amount,
            String currency,
            OffsetDateTime confirmedAt
    ) {}

    record PaymentFailedEvent(
            UUID bookingId,
            String reason,
            OffsetDateTime failedAt
    ) {}

    record PaymentRefundedEvent(
            UUID bookingId,
            BigDecimal amount,
            String currency,
            OffsetDateTime refundedAt
    ) {}
}
