package com.karrman.rider.repository;

import com.karrman.rider.domain.OutstationStop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OutstationStopRepository extends JpaRepository<OutstationStop, UUID> {
}
