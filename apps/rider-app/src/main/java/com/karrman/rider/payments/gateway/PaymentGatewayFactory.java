package com.karrman.rider.payments.gateway;

import com.karrman.rider.payments.enums.PaymentProvider;
import com.karrman.rider.payments.gateway.impl.LocalMockGateway;
import com.karrman.rider.payments.gateway.impl.RazorpayGateway;
import com.karrman.rider.payments.gateway.impl.StripeGateway;
import org.springframework.stereotype.Component;

@Component
public class PaymentGatewayFactory {

    public PaymentGateway get(PaymentProvider provider) {
        return switch (provider) {
            case RAZORPAY -> new RazorpayGateway();
            case STRIPE   -> new StripeGateway();
            case LOCAL    -> new LocalMockGateway();
        };
    }
}
