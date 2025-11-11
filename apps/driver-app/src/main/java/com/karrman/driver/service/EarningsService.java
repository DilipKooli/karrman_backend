package com.karrman.driver.service;

import com.karrman.driver.api.dto.EarningsResponse;
import com.karrman.driver.domain.DriverEarning;
import com.karrman.driver.repository.DriverEarningRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
public class EarningsService {

    private final DriverEarningRepository repo;

    public EarningsService(DriverEarningRepository repo) {
        this.repo = repo;
    }

    public EarningsResponse summary(UUID driverId, OffsetDateTime from, OffsetDateTime to, String currency) {
        OffsetDateTime f = from == null ? OffsetDateTime.now(ZoneOffset.UTC).minusDays(7) : from;
        OffsetDateTime t = to   == null ? OffsetDateTime.now(ZoneOffset.UTC) : to;

        List<DriverEarning> rows = repo.findByDriverIdAndCapturedAtBetween(driverId, f, t);
        long total = rows.stream()
                .filter(e -> currency == null || currency.equalsIgnoreCase(e.getCurrency()))
                .mapToLong(DriverEarning::getAmountMinor)
                .sum();

        long trips = rows.stream().map(DriverEarning::getTripId).distinct().count();

        return new EarningsResponse(total, currency != null ? currency : "INR",
                trips, f.toString() + ".." + t.toString());
    }
}
