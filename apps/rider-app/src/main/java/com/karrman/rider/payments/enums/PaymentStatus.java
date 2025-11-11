package com.karrman.rider.payments.enums;

public enum PaymentStatus {
    REQUIRES_PAYMENT_METHOD,
    REQUIRES_CONFIRMATION,
    REQUIRES_CAPTURE,
    SUCCEEDED,
    FAILED,
    CANCELLED,
    REFUNDED
}
