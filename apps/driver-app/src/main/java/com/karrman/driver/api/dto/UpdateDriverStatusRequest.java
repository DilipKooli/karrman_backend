package com.karrman.driver.api.dto;

import com.karrman.driver.enums.DriverStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateDriverStatusRequest(
        @NotNull DriverStatus status
) {}
