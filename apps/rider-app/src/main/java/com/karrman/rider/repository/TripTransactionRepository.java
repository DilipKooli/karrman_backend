package com.karrman.rider.repository;

import com.karrman.rider.domain.TripTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;


public interface TripTransactionRepository extends JpaRepository<TripTransaction, UUID> {}