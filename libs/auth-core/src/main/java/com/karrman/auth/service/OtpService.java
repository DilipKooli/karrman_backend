package com.karrman.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

//@Service
//public class OtpService {
//
//    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
//
//    private final StringRedisTemplate redis;
//    private final SmsSender sms;
//    private final SecureRandom random = new SecureRandom();
//
//    public OtpService(StringRedisTemplate redis, SmsSender sms) {
//        this.redis = redis;
//        this.sms = sms;
//    }
//
//    public void sendOtp(String type, String phone) {
//        String otpKey = "otp:" + type + ":code:" + phone;
//        String sendKey = "otp:" + type + ":sends:" + phone;
//
//        Long sends = redis.opsForValue().increment(sendKey);
//        redis.expire(sendKey, Duration.ofMinutes(10));
//        log.info("Sends {} Phone {}", sends, phone);
//        if (sends != null && sends > 3) {
//            throw new IllegalStateException("Too many OTP requests");
//        }
//
//        String otp = String.format("%06d", random.nextInt(999999));
//        redis.opsForValue().set(otpKey, otp, Duration.ofMinutes(5));
//        sms.sendOtp(phone, otp);
//
//        log.info("📤 Sent OTP for {} to {}", type, phone);
//    }
//
//    public boolean verifyOtp(String type, String phone, String code) {
//        String otpKey = "otp:" + type + ":code:" + phone;
//        String stored = redis.opsForValue().get(otpKey);
//        if (stored == null){
//            log.info("Type {} Code {} to Phone {}", type,code, phone);
//            return false;
//        }
//
//        if (!stored.equals(code)){
//            log.info("Type {} Stored {} Code {} to Phone {}", type,stored,code, phone);
//            return false;
//        }
//
//        redis.delete(otpKey);
//        return true;
//    }
//}


@Service
public class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private static final int MAX_SENDS = 3;          // make this configurable if you want
    private static final Duration SEND_WINDOW = Duration.ofMinutes(10);
    private static final Duration OTP_TTL = Duration.ofMinutes(5);

    private final StringRedisTemplate redis;
    private final SmsSender sms;
    private final SecureRandom random = new SecureRandom();

    public OtpService(StringRedisTemplate redis, SmsSender sms) {
        this.redis = redis;
        this.sms = sms;
    }

    public void sendOtp(String type, String phone) {
        String otpKey = "otp:" + type + ":code:" + phone;
        String sendKey = "otp:" + type + ":sends:" + phone;

        Long sends = redis.opsForValue().increment(sendKey);

        // set the window only on first send
        if (sends != null && sends == 1L) {
            redis.expire(sendKey, SEND_WINDOW);
        }

        log.info("Sends {} Phone {}", sends, phone);
//        if (sends != null && sends > MAX_SENDS) {
//            log.warn("Too many OTP requests for type={} phone={}", type, phone);
//            throw new IllegalStateException("Too many OTP requests");
//        }

        // ensure 6-digit OTP, 000000–999999
        String otp = String.format("%06d", random.nextInt(1_000_000));

        redis.opsForValue().set(otpKey, otp, OTP_TTL);
        sms.sendOtp(phone, otp);

        log.info("📤 Sent OTP for {} to {}", type, phone);
    }

    public boolean verifyOtp(String type, String phone, String code) {
        String otpKey = "otp:" + type + ":code:" + phone;
        String sendKey = "otp:" + type + ":sends:" + phone;

        String stored = redis.opsForValue().get(otpKey);
        if (stored == null) {
            log.info("No OTP stored. Type {} Code {} Phone {}", type, code, phone);
            return false;
        }

        if (!stored.equals(code)) {
            log.info("OTP mismatch. Type {} Stored {} Code {} Phone {}", type, stored, code, phone);
            return false;
        }

        // success: clear OTP and reset send counter
        redis.delete(otpKey);
        redis.delete(sendKey);
        return true;
    }
}
