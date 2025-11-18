package com.karrman.rider.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import  com.karrman.rider.api.dto.RouteInfoDto;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response returned after creating a ride search")
public class SearchResponseDto {

    @Schema(description = "Unique identifier for the search", example = "a176bf5d-0f64-4e2b-8357-d93b96c29a45")
    private UUID searchId;

    @Schema(description = "Trip type (regular | airport | outstation)", example = "regular")
    private String tripType;

    @Schema(description = "Indicates if this is a round-trip ride", example = "false")
    private boolean isRoundTrip;

    @Schema(description = "Scheduled ride time in ISO format", example = "2025-11-13T06:30:00Z")
    private Instant scheduledAt;

    @Schema(description = "Search expiry time in ISO format", example = "2025-11-13T06:40:00Z")
    private Instant searchExpiry;

    @Schema(description = "Embedded route info")
    private RouteInfoDto routeInfo;
}
