package com.karrman.rider.payments.dto;

import com.karrman.rider.payments.enums.*;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID bookingId,
        PaymentProvider provider,
        PaymentMode mode,
        PaymentMethodType methodType,
        PaymentStatus status,
        long amountMinor,
        String currency,
        String clientSecret,
        String providerPaymentId,
        String customerRef,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) { }
