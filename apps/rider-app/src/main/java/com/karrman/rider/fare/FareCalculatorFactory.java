package com.karrman.rider.fare;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class FareCalculatorFactory {

    private final Map<String, FareCalculator> calculators;

    public FareCalculatorFactory(List<FareCalculator> list) {
        this.calculators = list.stream()
                .collect(Collectors.toMap(FareCalculator::getTripType, Function.identity()));
    }

    public FareCalculator resolve(String tripType) {
        return calculators.getOrDefault(tripType, calculators.get("regular"));
    }
}
