package com.karrman.rider.payments.gateway.impl;

import com.karrman.rider.payments.domain.Payment;
import com.karrman.rider.payments.dto.ConfirmPaymentRequest;
import com.karrman.rider.payments.enums.PaymentStatus;
import com.karrman.rider.payments.gateway.PaymentGateway;

import java.util.UUID;

public class LocalMockGateway implements PaymentGateway {

    @Override
    public void createIntent(Payment p) {
        p.setProviderPaymentId("local_" + UUID.randomUUID());
        p.setClientSecret("secret_" + p.getId());
        p.setStatus(PaymentStatus.REQUIRES_CONFIRMATION);
    }

    @Override
    public void confirm(Payment p, ConfirmPaymentRequest req) {
        // Simulate success; in real provider, check token & risk
        p.setStatus(PaymentStatus.REQUIRES_CAPTURE);
    }

    @Override
    public void capture(Payment p) {
        p.setStatus(PaymentStatus.SUCCEEDED);
    }

    @Override
    public void refund(Payment p, long amountMinor, String reason) {
        p.setStatus(PaymentStatus.REFUNDED);
    }

    @Override
    public String validateAndParseWebhook(String signature, String body) {
        // local passthrough; real gateways should validate HMAC
        return "local.event";
    }
}
