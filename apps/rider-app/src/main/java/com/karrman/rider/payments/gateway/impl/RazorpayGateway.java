package com.karrman.rider.payments.gateway.impl;

import com.karrman.rider.payments.domain.Payment;
import com.karrman.rider.payments.dto.ConfirmPaymentRequest;
import com.karrman.rider.payments.enums.PaymentStatus;
import com.karrman.rider.payments.gateway.PaymentGateway;

public class RazorpayGateway implements PaymentGateway {
    @Override
    public void createIntent(Payment p) {
        // call razorpay orders.create(...)
        p.setProviderPaymentId("rzp_order_" + p.getId());
        p.setClientSecret("rzp_client_secret_" + p.getId());
        p.setStatus(PaymentStatus.REQUIRES_CONFIRMATION);
    }

    @Override
    public void confirm(Payment p, ConfirmPaymentRequest req) {
        // call payment capture/confirm equivalent
        p.setStatus(PaymentStatus.REQUIRES_CAPTURE);
    }

    @Override
    public void capture(Payment p) {
        // call payments.capture(...)
        p.setStatus(PaymentStatus.SUCCEEDED);
    }

    @Override
    public void refund(Payment p, long amountMinor, String reason) {
        // call payments.refund(...)
        p.setStatus(PaymentStatus.REFUNDED);
    }

    @Override
    public String validateAndParseWebhook(String signature, String body) {
        // verify HMAC w/ secret
        return "razorpay.event";
    }
}
