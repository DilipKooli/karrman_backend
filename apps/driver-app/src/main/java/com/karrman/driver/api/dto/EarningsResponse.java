package com.karrman.driver.api.dto;

public record EarningsResponse(
        long totalAmountMinor,
        String currency,
        long tripsCount,
        String window // e.g., "2025-11-01T00:00Z..2025-11-07T00:00Z"
) {}
