package com.karrman.rider.payments.dto;

import com.karrman.rider.payments.enums.PaymentMethodType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ConfirmPaymentRequest(
        @NotNull PaymentMethodType methodType,
        @NotBlank String paymentMethodToken,  // token/id handles (UPI intent, card token, etc.)
        String metadataJson
) { }
