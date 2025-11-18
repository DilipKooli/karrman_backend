package com.karrman.rider.api.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Builder
public record RideSearchRequestDto(
        @NotNull UUID riderId,

        // aliases keep old clients working
        @NotBlank @JsonAlias({"from","fromLocation","pickupAddress"})
        String pickupAddress,

        @NotBlank @JsonAlias({"to","toLocation","dropAddress"})
        String dropAddress,

        @NotNull Double fromLat,
        @NotNull Double fromLon,
        @NotNull Double toLat,
        @NotNull Double toLon,

        @NotNull Double distance,
        @NotNull Integer etaMinutes,

        @NotBlank @Pattern(regexp = "regular|airport|outstation")
        String tripType,

        @Pattern(regexp = "to|from") String airportOption, // required for airport, validated in controller

        Instant scheduledAt,   // ISO time from client

        String pickupPlaceId,
        String dropPlaceId,
        BigDecimal fareHint,

        // Optional GeoJSON maps (kept as Map so we can store jsonb without extra libs)
        Map<String,Object> pickupLocation,
        Map<String,Object> dropLocation,

        @Valid List<OutstationStopDto> stops
) {
    public record OutstationStopDto(
            @NotNull Integer stopOrder,
            @NotBlank String stopAddress,
            @NotNull Map<String,Object> stopLocation,
            String stopPlaceId
    ) {}
}
