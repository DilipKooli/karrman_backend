package com.karrman.rider.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Route information (origin, destination, distance)")
public class RouteInfoDto {

    @Schema(description = "Total distance in kilometers", example = "6.2")
    private Double distanceKm;

    @Schema(description = "Pickup location text", example = "Koramangala, Bengaluru")
    private String from;

    @Schema(description = "Drop location text", example = "MG Road, Bengaluru")
    private String to;
}
