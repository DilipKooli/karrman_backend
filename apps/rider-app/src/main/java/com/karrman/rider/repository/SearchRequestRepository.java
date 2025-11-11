package com.karrman.rider.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import com.karrman.rider.domain.SearchRequest;
public interface SearchRequestRepository extends JpaRepository<SearchRequest, UUID> {
}
