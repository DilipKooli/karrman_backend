package com.karrman.driver.repository;

import com.karrman.driver.domain.DriverEarning;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface DriverEarningRepository extends JpaRepository<DriverEarning, UUID> {
    List<DriverEarning> findByDriverIdAndCapturedAtBetween(UUID driverId, OffsetDateTime from, OffsetDateTime to);
}
