package com.karrman.auth.dto;

import java.util.UUID;

public record AuthResponse(UUID userId, String phoneNumber, String token, String role) {}
