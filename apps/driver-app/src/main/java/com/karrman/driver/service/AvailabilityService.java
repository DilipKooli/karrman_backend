package com.karrman.driver.service;

import com.karrman.driver.api.dto.SetAvailabilityRequest;
import com.karrman.driver.domain.DriverAvailability;
import com.karrman.driver.repository.DriverAvailabilityRepository;
import com.karrman.driver.repository.DriverRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AvailabilityService {

    private final DriverAvailabilityRepository availRepo;
    private final DriverRepository driverRepo;

    public AvailabilityService(DriverAvailabilityRepository availRepo, DriverRepository driverRepo) {
        this.availRepo = availRepo;
        this.driverRepo = driverRepo;
    }

    @Transactional
    public DriverAvailability set(SetAvailabilityRequest req) {
        // ensure driver exists
        driverRepo.findById(req.driverId())
                .orElseThrow(() -> new IllegalArgumentException("Driver not found"));

        DriverAvailability av = availRepo.findById(req.driverId()).orElseGet(() -> {
            DriverAvailability nv = new DriverAvailability();
            nv.setDriverId(req.driverId());
            return nv;
        });

        if (req.active() != null) av.setActive(req.active());
        if (req.lat() != null) av.setLat(req.lat());
        if (req.lon() != null) av.setLon(req.lon());

        return availRepo.save(av);
    }

    public DriverAvailability get(UUID driverId) {
        return availRepo.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException("Availability not found"));
    }
}
