package com.karrman.rider.repository;

import com.karrman.rider.domain.SearchRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SearchRequestRepository extends JpaRepository<SearchRequest, UUID> {
}
