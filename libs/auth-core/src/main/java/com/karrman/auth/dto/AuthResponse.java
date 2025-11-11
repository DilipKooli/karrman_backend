package com.karrman.auth.dto;

import java.util.UUID;

public record AuthResponse(UUID userId, String phone, String jwtToken, String role) {}
