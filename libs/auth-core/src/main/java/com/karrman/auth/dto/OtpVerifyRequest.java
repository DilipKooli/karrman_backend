package com.karrman.auth.dto;

public record OtpVerifyRequest(String phone, String code, String name) {}
