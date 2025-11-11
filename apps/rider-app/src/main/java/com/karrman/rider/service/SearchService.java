package com.karrman.rider.service;

import com.karrman.rider.domain.SearchRequest;
import com.karrman.rider.repository.SearchRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class SearchService {

    private final SearchRequestRepository searchRequestRepository;

    public SearchService(SearchRequestRepository searchRequestRepository) {
        this.searchRequestRepository = searchRequestRepository;
    }

    @Transactional
    public SearchRequest createSearch(UUID riderId, String from, String to, Double fromLat, Double fromLon, Double toLat, Double toLon, Double distance) {

        SearchRequest sr = new SearchRequest();
        sr.setRiderId(riderId);
        sr.setFromLocation(from);
        sr.setToLocation(to);
        sr.setFromLat(fromLat);
        sr.setFromLon(fromLon);
        sr.setToLat(toLat);
        sr.setToLon(toLon);
        sr.setDistance(distance);
        sr.setValidTill(Instant.now().plusSeconds(600)); // 10 min expiry
        sr.setCreatedAt(Instant.now());

        return searchRequestRepository.save(sr);
    }
}
