package com.karrman.driver.api.controller;

import com.karrman.auth.dto.*;
import com.karrman.driver.service.DriverAuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/driver/auth")
public class DriverAuthController {

    private final DriverAuthService service;

    public DriverAuthController(DriverAuthService service) {
        this.service = service;
    }

    /** Request OTP */
    @PostMapping("/otp/send")
    public ResponseEntity<String> sendOtp(@RequestBody OtpSendRequest req) {
        service.sendOtp(req.phone());
        return ResponseEntity.ok("OTP sent successfully");
    }

    /** Verify OTP and issue JWT */
    @PostMapping("/otp/verify")
    public ResponseEntity<AuthResponse> verifyOtp(@RequestBody OtpVerifyRequest req) {
        return ResponseEntity.ok(service.verifyOtp(req));
    }
}
