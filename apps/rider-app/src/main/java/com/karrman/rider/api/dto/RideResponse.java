package com.karrman.rider.api.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for ride events, isolated from Hibernate entities.
 */
public class RideResponse {

    private UUID id;
    private String status;
    private Double traveledDistance;
    private Instant rideStartTime;
    private Instant rideEndTime;
    private Instant createdAt;
    private UUID bookingId;

    public RideResponse(UUID id, String status, Double traveledDistance,
                        Instant rideStartTime, Instant rideEndTime,
                        Instant createdAt, UUID bookingId) {
        this.id = id;
        this.status = status;
        this.traveledDistance = traveledDistance;
        this.rideStartTime = rideStartTime;
        this.rideEndTime = rideEndTime;
        this.createdAt = createdAt;
        this.bookingId = bookingId;
    }

    // Getters only (immutability)
    public UUID getId() { return id; }
    public String getStatus() { return status; }
    public Double getTraveledDistance() { return traveledDistance; }
    public Instant getRideStartTime() { return rideStartTime; }
    public Instant getRideEndTime() { return rideEndTime; }
    public Instant getCreatedAt() { return createdAt; }
    public UUID getBookingId() { return bookingId; }
}
