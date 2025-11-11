package com.karrman.rider.service;

import com.karrman.auth.dto.AuthResponse;
import com.karrman.auth.dto.OtpVerifyRequest;
import com.karrman.auth.service.JwtService;
import com.karrman.auth.service.OtpService;
import com.karrman.rider.domain.Rider;
import com.karrman.rider.repository.RiderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class RiderAuthService {

    private final OtpService otpService;
    private final JwtService jwtService;
    private final RiderRepository repo;

    public RiderAuthService(OtpService otpService, JwtService jwtService, RiderRepository repo) {
        this.otpService = otpService;
        this.jwtService = jwtService;
        this.repo = repo;
    }

    public void sendOtp(String phone) {
        otpService.sendOtp("rider", phone);
    }

    @Transactional
    public AuthResponse verifyOtp(OtpVerifyRequest req) {
        boolean verified = otpService.verifyOtp("rider", req.phone(), req.code());
        if (!verified)
            throw new IllegalArgumentException("Invalid or expired OTP");

        Rider r = repo.findByPhoneNumber(req.phone()).orElseGet(() -> {
            Rider nr = new Rider();
            nr.setId(UUID.randomUUID());
            nr.setName(req.name() != null ? req.name() : "New Rider");
            nr.setPhoneNumber(req.phone());
            return repo.save(nr);
        });

        String token = jwtService.issue(r.getPhoneNumber(), Map.of(
                "riderId", r.getId().toString(),
                "role", "RIDER"
        ));

        return new AuthResponse(r.getId(), r.getPhoneNumber(), token, "RIDER");
    }
}
