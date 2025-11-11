package com.karrman.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LogSmsSender implements SmsSender {
    private static final Logger log = LoggerFactory.getLogger(LogSmsSender.class);
    @Override
    public void sendOtp(String phone, String otp) {
        log.info("📱 [DEV] Sending OTP {} to {}", otp, phone);
    }
}
