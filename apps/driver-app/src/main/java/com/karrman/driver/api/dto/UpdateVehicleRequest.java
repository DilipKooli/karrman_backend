package com.karrman.driver.api.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateVehicleRequest(
        @Size(max = 80) String model,
        @Size(max = 40) String color,
        @Size(max = 64) String rcNumber,
        LocalDate insuranceValidTill
) {}
