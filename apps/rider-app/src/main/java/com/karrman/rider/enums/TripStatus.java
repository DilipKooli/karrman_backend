package com.karrman.rider.enums;

/**
 * TripStatus – Mirrors the lifecycle of a trip (aligned with driver-app)
 */
public enum TripStatus {
    PENDING,      // booking created but not yet assigned
    ASSIGNED,     // driver assigned, waiting to start
    IN_PROGRESS,  // ride started
    COMPLETED,    // ride ended successfully
    CANCELLED;    // cancelled before completion
}
