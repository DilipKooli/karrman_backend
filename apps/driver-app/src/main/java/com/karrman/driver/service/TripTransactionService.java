package com.karrman.driver.service;

import com.karrman.driver.domain.TripTransaction;
import com.karrman.driver.repository.TripTransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TripTransactionService {

    private final TripTransactionRepository repository;

    public TripTransactionService(TripTransactionRepository repository) {
        this.repository = repository;
    }

    public List<TripTransaction> getAllTrips() {
        return repository.findAll();
    }
}
