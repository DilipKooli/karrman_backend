package com.karrman.rider.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FareBreakdownDto {
    private String vehicleType;
    private String tripType;
    private boolean isRoundTrip;

    private BigDecimal baseFare;
    private BigDecimal distanceCost;
    private BigDecimal timeCost;
    private BigDecimal waitingCost;

    private BigDecimal discountApplied;
    private BigDecimal premiumApplied;
    private BigDecimal surgeMultiplier;

    private BigDecimal finalFare;
    private String currency;
    private Instant validTill;
}
