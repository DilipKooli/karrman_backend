package com.karrman.driver.repository;

import com.karrman.driver.domain.TripTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TripTransactionRepository extends JpaRepository<TripTransaction, UUID> {
    Optional<TripTransaction> findByBookingId(UUID bookingId);

    Optional<TripTransaction> findById(UUID tripId);
}
