package com.karrman.rider.service;

import com.karrman.rider.domain.Booking;
import com.karrman.rider.domain.Ride;
import com.karrman.rider.repository.BookingRepository;
import com.karrman.rider.repository.RideRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class RideService {

    private final RideRepository rideRepository;
    private final BookingRepository bookingRepository;

    public RideService(RideRepository rideRepository, BookingRepository bookingRepository) {
        this.rideRepository = rideRepository;
        this.bookingRepository = bookingRepository;
    }

    public Ride startRide(UUID bookingId, Double startLat, Double startLon) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        Ride ride = new Ride();
        ride.setBooking(booking);
        ride.setStatus("STARTED");
        ride.setStartLat(startLat);
        ride.setStartLon(startLon);
        ride.setProviderId(booking.getProviderId());
        ride.setProviderName(booking.getProviderName());
        ride.setCurrency("INR");
        ride.setRideStartTime(Instant.now());
        ride.setFare(BigDecimal.ZERO);
        ride.setCreatedAt(Instant.now());

        return rideRepository.save(ride);
    }

    public Ride endRide(UUID rideId, Double endLat, Double endLon, BigDecimal fare, Double distance) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new RuntimeException("Ride not found"));

        ride.setEndLat(endLat);
        ride.setEndLon(endLon);
        ride.setFare(fare);
        ride.setTraveledDistance(distance);
        ride.setStatus("COMPLETED");
        ride.setRideEndTime(Instant.now());

        return rideRepository.save(ride);
    }

    public Ride getRide(UUID rideId) {
        return rideRepository.findById(rideId)
                .orElseThrow(() -> new RuntimeException("Ride not found"));
    }
}
