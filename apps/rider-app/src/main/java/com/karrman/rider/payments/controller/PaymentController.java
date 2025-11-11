package com.karrman.rider.payments.controller;

import com.karrman.rider.payments.dto.*;
import com.karrman.rider.payments.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService svc;

    public PaymentController(PaymentService svc) {
        this.svc = svc;
    }

    @PostMapping("/intent")
    public ResponseEntity<PaymentResponse> createIntent(@Valid @RequestBody CreatePaymentIntentRequest req) {
        return ResponseEntity.ok(svc.createIntent(req));
    }

    @PostMapping("/confirm/{paymentId}")
    public ResponseEntity<PaymentResponse> confirm(@PathVariable UUID paymentId,
                                                   @Valid @RequestBody ConfirmPaymentRequest req) {
        return ResponseEntity.ok(svc.confirm(paymentId, req));
    }

    @PostMapping("/capture/{paymentId}")
    public ResponseEntity<PaymentResponse> capture(@PathVariable UUID paymentId) {
        return ResponseEntity.ok(svc.capture(paymentId));
    }

    @PostMapping("/refund/{paymentId}")
    public ResponseEntity<PaymentResponse> refund(@PathVariable UUID paymentId,
                                                  @Valid @RequestBody RefundRequest req) {
        return ResponseEntity.ok(svc.refund(paymentId, req));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> get(@PathVariable UUID paymentId) {
        return ResponseEntity.ok(svc.get(paymentId));
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook(@RequestHeader(name="X-Provider", required=false) String provider,
                                        @RequestHeader(name="X-Signature", required=false) String signature,
                                        @RequestBody String body) {
        svc.webhook(provider, signature, body);
        return ResponseEntity.ok().build();
    }
}
