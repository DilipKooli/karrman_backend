package com.karrman.rider.repository;

import com.karrman.rider.domain.Quote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface QuoteRepository extends JpaRepository<Quote, UUID> {

//    @Query("SELECT q FROM Quote q LEFT JOIN FETCH q.request WHERE q.id = :id")
//    Optional<Quote> findByIdWithRequest(@Param("id") UUID id);
}
