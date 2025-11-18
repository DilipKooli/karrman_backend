package com.karrman.rider.api.controller;

import com.karrman.auth.dto.*;
import com.karrman.common.ApiResponse;
import com.karrman.rider.service.RiderAuthService;
import org.apache.kafka.shaded.com.google.protobuf.Api;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rider/auth")
public class RiderAuthController {

    private final RiderAuthService service;

    public RiderAuthController(RiderAuthService service) {
        this.service = service;
    }

    /**
     * Request OTP
     */
    @PostMapping("/otp/send")
    public ResponseEntity<ApiResponse<Object>> sendOtp(@RequestBody OtpSendRequest req) {
        service.sendOtp(req.phone());
        return ResponseEntity.ok(ApiResponse.ok("OTP sent successfully"));
    }

    /** Verify OTP and issue JWT */
    @PostMapping("/otp/verify")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyOtp(@RequestBody OtpVerifyRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("OTP Verified",service.verifyOtp(req)));
    }
}
