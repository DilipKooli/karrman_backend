package com.karrman.driver.api.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.UUID;

public record RegisterVehicleRequest(
        @NotNull UUID driverId,
        @NotBlank @Size(max = 32) String registrationNumber,
        @Size(max = 80) String model,
        @Size(max = 40) String color,
        @Size(max = 64) String rcNumber,
        LocalDate insuranceValidTill
) {}
