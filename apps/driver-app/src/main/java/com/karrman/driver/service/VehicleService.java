package com.karrman.driver.service;

import com.karrman.driver.api.dto.RegisterVehicleRequest;
import com.karrman.driver.api.dto.UpdateVehicleRequest;
import com.karrman.driver.domain.Vehicle;
import com.karrman.driver.repository.DriverRepository;
import com.karrman.driver.repository.VehicleRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class VehicleService {
    private static final Logger log = LoggerFactory.getLogger(VehicleService.class);

    private final VehicleRepository vehicles;
    private final DriverRepository drivers;

    public VehicleService(VehicleRepository vehicles, DriverRepository drivers) {
        this.vehicles = vehicles;
        this.drivers = drivers;
    }

    @Transactional
    public Vehicle register(RegisterVehicleRequest req) {
        // ensure driver exists
        drivers.findById(req.driverId())
                .orElseThrow(() -> new IllegalArgumentException("Driver not found: " + req.driverId()));

        // guard uniqueness by registration number
        vehicles.findByRegistrationNumber(req.registrationNumber())
                .ifPresent(v -> { throw new IllegalArgumentException("Registration already exists"); });

        Vehicle v = new Vehicle();
        v.setId(UUID.randomUUID());
        v.setDriverId(req.driverId());
        v.setRegistrationNumber(req.registrationNumber());
        v.setModel(req.model());
        v.setColor(req.color());
        v.setRcNumber(req.rcNumber());
        v.setInsuranceValidTill(req.insuranceValidTill());

        try {
            v = vehicles.save(v);
        } catch (DataIntegrityViolationException ex) {
            // race-safe: re-check unique key
            vehicles.findByRegistrationNumber(req.registrationNumber())
                    .ifPresent(existing -> {
                        throw new IllegalArgumentException("Registration already exists");
                    });
            throw ex;
        }

        log.info("Registered vehicle id={} reg={}", v.getId(), v.getRegistrationNumber());
        return v;
    }

    public Vehicle get(UUID vehicleId) {
        return vehicles.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + vehicleId));
    }

    public List<Vehicle> listByDriver(UUID driverId) {
        // optional: validate driver existence; listing without driver might be okay if you trust ID
        return vehicles.findByDriverId(driverId);
    }

    @Transactional
    public Vehicle update(UUID vehicleId, UpdateVehicleRequest req) {
        Vehicle v = get(vehicleId);
        if (req.model() != null) v.setModel(req.model());
        if (req.color() != null) v.setColor(req.color());
        if (req.rcNumber() != null) v.setRcNumber(req.rcNumber());
        if (req.insuranceValidTill() != null) v.setInsuranceValidTill(req.insuranceValidTill());
        return vehicles.save(v);
    }

    @Transactional
    public void delete(UUID vehicleId) {
        Vehicle v = get(vehicleId);
        vehicles.delete(v);
        log.info("Deleted vehicle id={} reg={}", v.getId(), v.getRegistrationNumber());
    }
}
