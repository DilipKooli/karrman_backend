package com.karrman.rider.api.dto;

import com.karrman.rider.domain.Booking;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BookingResponse(
        UUID id,
        UUID riderId,
        String providerId,
        String providerName,
        BigDecimal fare,
        String currency,
        String status,
        Instant createdAt,
        Instant updatedAt,
        Instant startTime,
        String pickupAddress,
        String dropAddress,
        Double distance,
        Double fromLat,
        Double fromLon,
        Double toLat,
        Double toLon,
        Boolean isAdvancedBooking
) {
    // Factory method to convert Booking entity to DTO
    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getRiderId(),
                booking.getProviderId(),
                booking.getProviderName(),
                booking.getFare(),
                booking.getCurrency(),
                booking.getStatus(),
                booking.getCreatedAt(),
                booking.getUpdatedAt(),
                booking.getStartTime(),
                booking.getPickupAddress(),
                booking.getDropAddress(),
                booking.getDistance(),
                booking.getFromLat(),
                booking.getFromLon(),
                booking.getToLat(),
                booking.getToLon(),
                booking.getIsAdvancedBooking()
        );
    }
}
