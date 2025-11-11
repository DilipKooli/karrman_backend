package com.karrman.rider.payments.dto;

import com.karrman.rider.payments.enums.*;
import jakarta.validation.constraints.*;

import java.util.UUID;

public record CreatePaymentIntentRequest(
        @NotNull UUID bookingId,
        @NotNull PaymentMode mode,                      // PREPAID | COD
        @NotNull PaymentProvider provider,              // RAZORPAY | STRIPE | LOCAL
        @NotNull @Positive long amountMinor,
        @NotBlank String currency,                      // "INR"
        PaymentMethodType methodType,                   // optional at intent
        String customerRef,                             // email/phone or provider customer id
        String metadataJson                             // optional JSON string
) { }
