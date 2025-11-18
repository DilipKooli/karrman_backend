package com.karrman.rider.repository;

import com.karrman.rider.domain.FareRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FareRuleRepository extends JpaRepository<FareRule, UUID> {

    @Query("""
           SELECT r FROM FareRule r
           WHERE r.active = true
           AND r.tripType = :tripType
           ORDER BY r.effectiveFrom DESC
           """)
    List<FareRule> findActiveByTripType(String tripType);
}
