package com.karrman.rider.payments.dto;

import jakarta.validation.constraints.Positive;

public record RefundRequest(
        @Positive long amountMinor,
        String reason
) { }
