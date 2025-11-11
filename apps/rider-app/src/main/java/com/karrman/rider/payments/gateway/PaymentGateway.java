package com.karrman.rider.payments.gateway;

import com.karrman.rider.payments.domain.Payment;
import com.karrman.rider.payments.dto.ConfirmPaymentRequest;

public interface PaymentGateway {
    /** Create provider intent. May set providerPaymentId/clientSecret on Payment */
    void createIntent(Payment payment);

    /** Confirm payment with method token (e.g., card/upi). May move to REQUIRES_CAPTURE or SUCCEEDED (if auto-capture). */
    void confirm(Payment payment, ConfirmPaymentRequest req);

    /** Capture an authorized payment (for 2-step flows). */
    void capture(Payment payment);

    /** Refund a captured payment. */
    void refund(Payment payment, long amountMinor, String reason);

    /** Validate incoming webhook body/signature; return provider event type/id */
    String validateAndParseWebhook(String signature, String body);
}
