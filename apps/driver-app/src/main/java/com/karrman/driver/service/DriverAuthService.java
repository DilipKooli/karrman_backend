package com.karrman.driver.service;

import com.karrman.auth.dto.AuthResponse;
import com.karrman.auth.dto.OtpVerifyRequest;
import com.karrman.auth.service.JwtService;
import com.karrman.auth.service.OtpService;
import com.karrman.driver.domain.Driver;
import com.karrman.driver.enums.DriverStatus;
import com.karrman.driver.repository.DriverRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class DriverAuthService {

    private final OtpService otpService;
    private final JwtService jwtService;
    private final DriverRepository repo;

    public DriverAuthService(OtpService otpService, JwtService jwtService, DriverRepository repo) {
        this.otpService = otpService;
        this.jwtService = jwtService;
        this.repo = repo;
    }

    /** Send OTP to driver’s phone */
    public void sendOtp(String phone) {
        otpService.sendOtp("driver", phone);
    }

    /** Verify OTP and auto-register driver if first-time */
    @Transactional
    public AuthResponse verifyOtp(OtpVerifyRequest req) {
        boolean verified = otpService.verifyOtp("driver", req.phone(), req.code());
        if (!verified)
            throw new IllegalArgumentException("Invalid or expired OTP");

        Driver d = repo.findByPhone(req.phone()).orElseGet(() -> {
            Driver nd = new Driver();
            nd.setId(UUID.randomUUID());
            nd.setName(req.name() != null ? req.name() : "New Driver");
            nd.setPhone(req.phone());
            nd.setStatus(DriverStatus.OFFLINE);
            return repo.save(nd);
        });

        String token = jwtService.issue(d.getPhone(), Map.of(
                "driverId", d.getId().toString(),
                "role", "DRIVER"
        ));

        return new AuthResponse(d.getId(), d.getPhone(), token, "DRIVER");
    }
}
