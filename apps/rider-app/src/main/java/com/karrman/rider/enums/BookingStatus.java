package com.karrman.rider.enums;

/**
 * BookingStatus
 * --------------
 * Represents the end-to-end booking lifecycle
 * from request → confirmation → completion or cancellation.
 */
public enum BookingStatus {

    /** Awaiting confirmation from provider */
    PENDING,

    /** Booking confirmed but not yet started */
    CONFIRMED,

    /** Ride is actively in progress */
    IN_PROGRESS,

    /** Ride completed successfully */
    COMPLETED,

    /** Booking cancelled (either by rider or driver) */
    CANCELLED
}
