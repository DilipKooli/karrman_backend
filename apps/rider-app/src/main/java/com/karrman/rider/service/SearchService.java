//package com.karrman.rider.service;
//
//import com.karrman.rider.domain.SearchRequest;
//import com.karrman.rider.repository.SearchRequestRepository;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.Instant;
//import java.util.UUID;
//
//@Service
//public class SearchService {
//
//    private final SearchRequestRepository searchRequestRepository;
//
//    public SearchService(SearchRequestRepository searchRequestRepository) {
//        this.searchRequestRepository = searchRequestRepository;
//    }
//
//    @Transactional
//    public SearchRequest createSearch(UUID riderId, String from, String to, Double fromLat, Double fromLon, Double toLat, Double toLon, Double distance) {
//
//        SearchRequest sr = new SearchRequest();
//        sr.setRiderId(riderId);
//        sr.setFromLocation(from);
//        sr.setToLocation(to);
//        sr.setFromLat(fromLat);
//        sr.setFromLon(fromLon);
//        sr.setToLat(toLat);
//        sr.setToLon(toLon);
//        sr.setDistance(distance);
//        sr.setValidTill(Instant.now().plusSeconds(600)); // 10 min expiry
//        sr.setCreatedAt(Instant.now());
//
//        return searchRequestRepository.save(sr);
//    }
//}
//
//
//package com.karrman.rider.service;
//
//import com.karrman.rider.api.dto.RideSearchRequestDto;
//import com.karrman.rider.domain.OutstationStop;
//import com.karrman.rider.domain.SearchRequest;
//import com.karrman.rider.repository.OutstationStopRepository;
//import com.karrman.rider.repository.SearchRequestRepository;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.Instant;
//import java.util.*;
//
//@Service
//public class SearchService {
//
//    private final SearchRequestRepository searchRequestRepository;
//    private final OutstationStopRepository outstationStopRepository;
//
//    public SearchService(SearchRequestRepository searchRequestRepository,
//                         OutstationStopRepository outstationStopRepository) {
//        this.searchRequestRepository = searchRequestRepository;
//        this.outstationStopRepository = outstationStopRepository;
//    }
//
//    @Transactional
//    public SearchRequest createSearch(RideSearchRequestDto req) {
//        UUID id = UUID.randomUUID();
//
//        SearchRequest sr = SearchRequest.builder()
//                .id(id)
//                .riderId(req.riderId())
//                .fromLocation(req.pickupAddress())
//                .toLocation(req.dropAddress())
//                .fromLat(req.fromLat())
//                .fromLon(req.fromLon())
//                .toLat(req.toLat())
//                .toLon(req.toLon())
//                .distance(req.distance())
//                .validTill(Instant.now().plusSeconds(600))
//                // new fields
//                .tripType(req.tripType())
//                .scheduledAt(req.scheduledAt())
//                .pickupPlaceId(req.pickupPlaceId())
//                .dropPlaceId(req.dropPlaceId())
//                .etaMinutes(req.etaMinutes())
//                .airportOption(req.airportOption())
//                .pickupGeo(req.pickupLocation())
//                .dropGeo(req.dropLocation())
//                .fareHint(req.fareHint())
//                .build();
//
//        // Persist SearchRequest
//        sr = searchRequestRepository.save(sr);
//
//        // Persist outstation stops (if any)
//        if ("outstation".equals(req.tripType()) && req.stops() != null) {
//            List<OutstationStop> batch = new ArrayList<>(req.stops().size());
//            for (var s : req.stops()) {
//                var coords = (List<?>) s.stopLocation().get("coordinates");
//                double lon = ((Number)coords.get(0)).doubleValue();
//                double lat = ((Number)coords.get(1)).doubleValue();
//
//                batch.add(OutstationStop.builder()
//                        .id(UUID.randomUUID())
//                        .searchRequest(sr)
//                        .stopOrder(s.stopOrder().shortValue())
//                        .stopAddress(s.stopAddress())
//                        .stopLat(lat)
//                        .stopLon(lon)
//                        .stopPlaceId(s.stopPlaceId())
//                        .stopGeo(s.stopLocation())
//                        .build());
//            }
//            outstationStopRepository.saveAll(batch);
//            sr.setStops(batch);
//        }
//
//        // Immediate vs scheduled handling (hook points)
//        if (sr.getScheduledAt() == null || sr.getScheduledAt().isBefore(Instant.now().plusSeconds(120))) {
//            // TODO: call estimate/quote generation pipeline now
//            // estimateService.generateEstimates(sr.getId());
//        } else {
//            // TODO: enqueue a scheduler job to run some minutes before scheduledAt
//            // schedulerService.scheduleSearch(sr.getId(), sr.getScheduledAt().minus(Duration.ofMinutes(10)));
//        }
//
//        return sr;
//    }
//
//    // Backward-compat shim for your old caller (optional; remove when migrated)
//    @Transactional
//    public SearchRequest createSearch(UUID riderId, String from, String to,
//                                      Double fromLat, Double fromLon, Double toLat, Double toLon, Double distance) {
//        return createSearch(RideSearchRequestDto.builder()
//                .riderId(riderId)
//                .pickupAddress(from)
//                .dropAddress(to)
//                .fromLat(fromLat).fromLon(fromLon)
//                .toLat(toLat).toLon(toLon)
//                .distance(distance)
//                .etaMinutes(0)
//                .tripType("regular")
//                .build());
//    }
//}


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

    /**
     * Creates a new SearchRequest record in DB.
     * Supports tripType (regular|airport|outstation),
     * scheduling, ETA, and round-trip fields.
     */
    @Transactional
    public SearchRequest createSearch(
            UUID riderId,
            String fromLocation,
            String toLocation,
            Double fromLat,
            Double fromLon,
            Double toLat,
            Double toLon,
            Double distance,
            String tripType,
            Instant scheduledAt,
            Integer etaMinutes,
            boolean isRoundTrip,
            Double totalDistance,
            String airportOption
    ) {
        SearchRequest sr = new SearchRequest();
        sr.setId(UUID.randomUUID());
        sr.setRiderId(riderId);
        sr.setFromLocation(fromLocation);
        sr.setToLocation(toLocation);
        sr.setFromLat(fromLat);
        sr.setFromLon(fromLon);
        sr.setToLat(toLat);
        sr.setToLon(toLon);
        sr.setDistance(distance);
        sr.setTripType(tripType);
        sr.setScheduledAt(scheduledAt);
        sr.setEtaMinutes(etaMinutes);
        sr.setRoundTrip(isRoundTrip);
        sr.setTotalDistance(totalDistance);
        sr.setAirportOption(airportOption);
        sr.setValidTill(Instant.now().plusSeconds(600)); // expires in 10 minutes
        sr.setCreatedAt(Instant.now());

        return searchRequestRepository.save(sr);
    }
}
