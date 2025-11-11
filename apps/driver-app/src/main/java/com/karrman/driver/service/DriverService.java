package com.karrman.driver.service;

import com.karrman.driver.api.dto.RegisterDriverRequest;
import com.karrman.driver.api.dto.UpdateDriverStatusRequest;
import com.karrman.driver.domain.Driver;
import com.karrman.driver.enums.DriverStatus;
import com.karrman.driver.repository.DriverRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DriverService {
    private static final Logger log = LoggerFactory.getLogger(DriverService.class);

    private final DriverRepository repo;

    public DriverService(DriverRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Driver register(RegisterDriverRequest req) {
        repo.findByPhone(req.phone()).ifPresent(d -> {
            throw new IllegalArgumentException("Phone already registered");
        });

        Driver d = new Driver();
        d.setId(UUID.randomUUID());
        d.setName(req.name());
        d.setPhone(req.phone());
        d.setRegion(req.region());
        d.setStatus(DriverStatus.OFFLINE);
        d = repo.save(d);

        log.info("Registered driver id={} phone={}", d.getId(), d.getPhone());
        return d;
    }

    public Driver get(UUID driverId) {
        return repo.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found: " + driverId));
    }

    @Transactional
    public Driver updateStatus(UUID driverId, UpdateDriverStatusRequest req) {
        Driver d = get(driverId);
        d.setStatus(req.status());
        return repo.save(d);
    }
}
