package com.karrman.driver.repository;

import com.karrman.driver.domain.DriverAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DriverAvailabilityRepository extends JpaRepository<DriverAvailability, UUID> { }
