//package com.karrman.driver.service;
//import com.karrman.driver.api.dto.EndRideRequest;
//import com.karrman.driver.api.dto.InitRideRequest;
//import com.karrman.driver.api.dto.StartRideRequest;
//import com.karrman.driver.domain.TripTransaction;
//import com.karrman.driver.enums.TripStatus;
//import com.karrman.driver.events.TripEventPublisher;
//import com.karrman.driver.repository.TripTransactionRepository;
//import com.karrman.events.TripStartedEvent;
//import com.karrman.events.TripEndedEvent;
//import com.karrman.events.TripCancelledEvent;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.OffsetDateTime;
//import java.time.ZoneOffset;
//import java.util.UUID;
//
///**
// * TripService
// * -----------
// * Orchestrates trip lifecycle for driver-app.
// * Each mutation emits a Kafka domain event to keep
// * rider-app and other subsystems eventually consistent.
// *
// * Author: Raghunandan Mali (Karrman Platform)
// */
//@Service
//public class TripService {
//
//    private static final Logger log = LoggerFactory.getLogger(TripService.class);
//
//    private final TripTransactionRepository repo;
//    private final TripEventPublisher publisher;
//
//    public TripService(TripTransactionRepository repo, TripEventPublisher publisher) {
//        this.repo = repo;
//        this.publisher = publisher;
//    }
//
//    /**
//     * Initialize a new TripTransaction from booking context.
//     * Idempotent by bookingId.
//     */
//    @Transactional
//    public TripTransaction init(InitRideRequest req) {
//        var existing = repo.findByBookingId(req.bookingId());
//        if (existing.isPresent()) {
//            log.info("⚠️ Trip already exists for bookingId={}", req.bookingId());
//            return existing.get();
//        }
//
//        var tx = new TripTransaction();
//        tx.setBookingId(req.bookingId());
//        tx.setRiderId(req.riderId());
//        tx.setDriverId(req.driverId());
//        tx.setVehicleId(req.vehicleId());
//        tx.setRouteCode(req.routeCode());
//        tx.setProviderId(req.providerId());
//        tx.setStatus(TripStatus.PENDING);
//        tx = repo.save(tx);
//
//        // publish typed event
//        publisher.publishTripStarted(new TripStartedEvent(
//                tx.getId(),
//                tx.getBookingId(),
//                tx.getRiderId(),
//                tx.getProviderId(),
//                OffsetDateTime.now(ZoneOffset.UTC)
//        ));
//
//        log.info("✅ Trip initialized: bookingId={} tripId={}", tx.getBookingId(), tx.getId());
//        return tx;
//    }
//
//    /**
//     * Mark trip as STARTED – records GPS start.
//     */
//    @Transactional
//    public TripTransaction start(UUID tripId, StartRideRequest req) {
//        var tx = repo.findById(tripId)
//                .orElseThrow(() -> new IllegalArgumentException("Trip not found: " + tripId));
//
//        tx.setStatus(TripStatus.STARTED);
//        tx.setStartTime(OffsetDateTime.now(ZoneOffset.UTC));
//        tx.setStartLat(req.startLat());
//        tx.setStartLon(req.startLon());
//        tx = repo.save(tx);
//
//        publisher.publishTripStarted(new TripStartedEvent(
//                tx.getId(),
//                tx.getBookingId(),
//                tx.getRiderId(),
//                tx.getProviderId(),
//                tx.getStartTime()
//        ));
//
//        log.info("🚗 Trip STARTED tripId={} bookingId={}", tripId, tx.getBookingId());
//        return tx;
//    }
//
//    /**
//     * Mark trip as ENDED – finalize GPS, fare, distance.
//     */
//    @Transactional
//    public TripTransaction end(UUID tripId, EndRideRequest req) {
//        var tx = repo.findById(tripId)
//                .orElseThrow(() -> new IllegalArgumentException("Trip not found: " + tripId));
//
//        tx.setStatus(TripStatus.ENDED);
//        tx.setEndTime(OffsetDateTime.now(ZoneOffset.UTC));
//        tx.setEndLat(req.endLat());
//        tx.setEndLon(req.endLon());
//        tx.setDistanceMeters(req.distanceMeters());
//        if (req.fareAmountMinor() != null) tx.setFareAmountMinor(req.fareAmountMinor());
//        if (req.currency() != null) tx.setCurrency(req.currency());
//        tx = repo.save(tx);
//
//        publisher.publishTripEnded(new TripEndedEvent(
//                tx.getId(),
//                tx.getBookingId(),
//                tx.getRiderId(),
//                tx.getProviderId(),
//                tx.getDistanceMeters(),
//                tx.getFareAmountMinor(),
//                tx.getCurrency(),
//                tx.getEndTime()
//        ));
//
//        log.info("🏁 Trip ENDED tripId={} bookingId={}", tripId, tx.getBookingId());
//        return tx;
//    }
//
//    /**
//     * Cancel a trip (by booking ID).
//     */
//    @Transactional
//    public void cancelByBookingId(UUID bookingId) {
//        repo.findByBookingId(bookingId).ifPresent(tx -> {
//            tx.setStatus(TripStatus.CANCELLED);
//            repo.save(tx);
//
//            publisher.publishTripCancelled(new TripCancelledEvent(
//                    tx.getId(),
//                    tx.getBookingId(),
//                    tx.getRiderId(),
//                    tx.getProviderId(),
//                    OffsetDateTime.now(ZoneOffset.UTC)
//            ));
//            log.info("❌ Trip CANCELLED bookingId={} tripId={}", bookingId, tx.getId());
//        });
//    }
//
//    /**
//     * Retrieve an existing trip by ID.
//     */
//    @Transactional(readOnly = true)
//    public TripTransaction get(UUID tripId) {
//        return repo.findById(tripId)
//                .orElseThrow(() -> new IllegalArgumentException("Trip not found: " + tripId));
//    }
//}


package com.karrman.driver.service;

import com.karrman.driver.api.dto.*;
import com.karrman.driver.domain.TripTransaction;
import com.karrman.driver.enums.TripStatus;
import com.karrman.driver.events.TripEventPublisher;
import com.karrman.driver.repository.TripTransactionRepository;
import com.karrman.events.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
public class TripService {

    private final TripTransactionRepository repo;
    private final TripEventPublisher publisher;

    public TripService(TripTransactionRepository repo, TripEventPublisher publisher) {
        this.repo = repo;
        this.publisher = publisher;
    }

    /** Initialize a new trip (usually after booking confirmation). */
    @Transactional
    public TripTransaction init(InitRideRequest req) {
        var existing = repo.findByBookingId(req.bookingId());
        if (existing.isPresent()) return existing.get();

        var tx = new TripTransaction();
        tx.setBookingId(req.bookingId());
        tx.setRiderId(req.riderId());
        tx.setDriverId(req.driverId());
        tx.setVehicleId(req.vehicleId());
        tx.setRouteCode(req.routeCode());
        tx.setProviderId(req.providerId());
        tx.setStatus(TripStatus.PENDING);

        tx = repo.save(tx);
        publisher.publishTripCreated(new TripCreatedEvent(
                tx.getId(),
                tx.getBookingId(),
                tx.getRiderId(),
                tx.getProviderId(),
                tx.getRouteCode(),
                tx.getCreatedAt()
        ));

        return tx;
    }

    /** Mark a trip as started — records GPS start and timestamp. */
    @Transactional
    public TripTransaction start(UUID tripId, StartRideRequest req) {
        var tx = repo.findById(tripId).orElseThrow();
        tx.setStatus(TripStatus.STARTED);
        tx.setStartTime(OffsetDateTime.now(ZoneOffset.UTC));
        tx.setStartLat(req.startLat());
        tx.setStartLon(req.startLon());

        tx = repo.save(tx);

        publisher.publishTripStarted(new TripStartedEvent(
                tx.getId(),
                tx.getBookingId(),
                tx.getRiderId(),
                tx.getProviderId(),
                tx.getStartLat(),
                tx.getStartLon(),
                tx.getStartTime()
        ));
        return tx;
    }

    /** Mark a trip as ended — records GPS end, fare, distance. */
    @Transactional
    public TripTransaction end(UUID tripId, EndRideRequest req) {
        var tx = repo.findById(tripId).orElseThrow();
        tx.setStatus(TripStatus.ENDED);
        tx.setEndTime(OffsetDateTime.now(ZoneOffset.UTC));
        tx.setEndLat(req.endLat());
        tx.setEndLon(req.endLon());
        tx.setDistanceMeters(req.distanceMeters());
        if (req.fareAmountMinor() != null) tx.setFareAmountMinor(req.fareAmountMinor());
        if (req.currency() != null) tx.setCurrency(req.currency());

        tx = repo.save(tx);

        publisher.publishTripEnded(new TripEndedEvent(
                tx.getId(),
                tx.getBookingId(),
                tx.getRiderId(),
                tx.getProviderId(),
                tx.getDistanceMeters(),
                (long) (tx.getFareAmountMinor() != null ? tx.getFareAmountMinor() / 100.0 : 0.0), // convert to Double
                tx.getCurrency(),
                tx.getEndTime()
        ));
        return tx;
    }

    /** Cancel a trip (by booking ID). */
    @Transactional
    public void cancelByBookingId(UUID bookingId) {
        repo.findByBookingId(bookingId).ifPresent(tx -> {
            tx.setStatus(TripStatus.CANCELLED);
            repo.save(tx);

            publisher.publishTripCancelled(new TripCancelledEvent(
                    tx.getId(),
                    tx.getBookingId(),
                    tx.getRiderId(),
                    tx.getProviderId(),
                    "Cancelled by driver",
                    OffsetDateTime.now(ZoneOffset.UTC)
            ));
        });
    }

    /** Retrieve a single trip. */
    @Transactional(readOnly = true)
    public TripTransaction get(UUID tripId) {
        return repo.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found: " + tripId));
    }
}
