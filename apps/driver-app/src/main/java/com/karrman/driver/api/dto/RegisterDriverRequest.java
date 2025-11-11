package com.karrman.driver.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterDriverRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 20)
        @Pattern(regexp = "^[0-9+\\- ]+$") String phone,
        @Size(max = 80) String region
) {}
