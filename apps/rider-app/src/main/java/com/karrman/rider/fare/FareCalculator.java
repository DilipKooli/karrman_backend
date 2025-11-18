package com.karrman.rider.fare;

import com.karrman.rider.domain.SearchRequest;
import java.math.BigDecimal;

public interface FareCalculator {
    BigDecimal calculateFare(SearchRequest request);
    String getTripType(); // "regular" | "airport" | "outstation"
}
