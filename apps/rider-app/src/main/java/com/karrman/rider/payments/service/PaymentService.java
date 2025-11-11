package com.karrman.rider.payments.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.karrman.events.*;
import com.karrman.rider.payments.domain.Payment;
import com.karrman.rider.payments.domain.PaymentTransaction;
import com.karrman.rider.payments.dto.*;
import com.karrman.rider.payments.enums.*;
import com.karrman.rider.payments.events.PaymentEventPublisher;
import com.karrman.rider.payments.gateway.PaymentGateway;
import com.karrman.rider.payments.gateway.PaymentGatewayFactory;
import com.karrman.rider.payments.repository.PaymentRepository;
import com.karrman.rider.payments.repository.PaymentTransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository payments;
    private final PaymentTransactionRepository txRepo;
    private final PaymentGatewayFactory gatewayFactory;
    private final PaymentEventPublisher publisher;
    @Autowired
    private ObjectMapper mapper;

    public PaymentService(PaymentRepository payments,
                          PaymentTransactionRepository txRepo,
                          PaymentGatewayFactory gatewayFactory,
                          PaymentEventPublisher publisher) {
        this.payments = payments;
        this.txRepo = txRepo;
        this.gatewayFactory = gatewayFactory;
        this.publisher = publisher;
    }

    private Payment toPersisted(Payment p) { return payments.save(p); }

    private void record(UUID paymentId, String type, String status, Long amount, String reason, String providerEvent, JsonNode payload) {
        var t = new PaymentTransaction();
        t.setPaymentId(paymentId);
        t.setType(type);
        t.setStatus(status);
        t.setAmountMinor(amount);
        t.setReason(reason);
        t.setProviderEvent(providerEvent);
        if (payload != null) t.setPayload(payload);
        txRepo.save(t);
    }

    public PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(
                p.getId(), p.getBookingId(), p.getProvider(), p.getMode(), p.getMethodType(),
                p.getStatus(), p.getAmountMinor(), p.getCurrency(),
                p.getClientSecret(), p.getProviderPaymentId(), p.getCustomerRef(),
                p.getCreatedAt(), p.getUpdatedAt()
        );
    }

    @Transactional
    public PaymentResponse createIntent(CreatePaymentIntentRequest req) {
        // idempotency by bookingId if needed:
        var existing = payments.findByBookingId(req.bookingId());
        if (existing.isPresent()) {
            log.info("ℹ️ Payment already exists for bookingId={}", req.bookingId());
            return toResponse(existing.get());
        }

        var p = new Payment();
        p.setBookingId(req.bookingId());
        p.setProvider(req.provider());
        p.setMode(req.mode());
        p.setMethodType(req.methodType());
        p.setStatus(req.mode() == PaymentMode.COD ? PaymentStatus.SUCCEEDED : PaymentStatus.REQUIRES_PAYMENT_METHOD);
        p.setAmountMinor(req.amountMinor());
        p.setCurrency(req.currency());
        p.setCustomerRef(req.customerRef());

        if (req.metadataJson() != null) {
            try {
                String json = new Gson().toJson(req.metadataJson());
                JsonNode metadataNode = mapper.readTree(json);
                p.setMetadata(metadataNode);
            } catch (Exception e) {
                // Log the error but don't break your flow
                log.error("Failed to parse metadata JSON: {}", e.getMessage(), e);
                // Optionally, set metadata as null or handle gracefully
                p.setMetadata(null);
            }
        }

        p = toPersisted(p);

        if (p.getMode() == PaymentMode.PREPAID) {
            var gateway = gatewayFactory.get(p.getProvider());
            gateway.createIntent(p);
            p = toPersisted(p);
            record(p.getId(), "INTENT", "OK", p.getAmountMinor(), null, "gateway.intent", null);
            publisher.publishInitiated(new PaymentInitiatedEvent(
                    p.getId(), p.getBookingId(), p.getAmountMinor(), p.getCurrency(),
                    p.getProvider().name(), p.getMode().name(), OffsetDateTime.now(ZoneOffset.UTC)
            ));
        } else {
            // COD: mark succeeded immediately
            record(p.getId(), "INTENT", "OK", p.getAmountMinor(), "COD", "cod.success", null);
            publisher.publishCaptured(new PaymentCapturedEvent(
                    p.getId(), p.getBookingId(), p.getAmountMinor(), p.getCurrency(), OffsetDateTime.now(ZoneOffset.UTC)
            ));
        }
        return toResponse(p);
    }

    @Transactional
    public PaymentResponse confirm(UUID paymentId, ConfirmPaymentRequest req) {
        var p = payments.findById(paymentId).orElseThrow();
        if (p.getStatus() == PaymentStatus.SUCCEEDED) return toResponse(p);
        var gateway = gatewayFactory.get(p.getProvider());
        try {
            gateway.confirm(p, req);
            p.setMethodType(req.methodType());
            p = toPersisted(p);
            record(p.getId(), "CONFIRM", "OK", p.getAmountMinor(), null, "gateway.confirm", null);
            publisher.publishConfirmed(new PaymentConfirmedEvent(
                    p.getId(), p.getBookingId(), p.getMethodType().name(), p.getProviderPaymentId(), OffsetDateTime.now(ZoneOffset.UTC)
            ));
            return toResponse(p);
        } catch (Exception ex) {
            record(p.getId(), "CONFIRM", "ERROR", p.getAmountMinor(), ex.getMessage(), "gateway.confirm.error", null);
            p.setStatus(PaymentStatus.FAILED);
            p = toPersisted(p);
            publisher.publishFailed(new PaymentFailedEvent(
                    p.getId(), p.getBookingId(), ex.getMessage(), OffsetDateTime.now(ZoneOffset.UTC)
            ));
            return toResponse(p);
        }
    }

    @Transactional
    public PaymentResponse capture(UUID paymentId) {
        var p = payments.findById(paymentId).orElseThrow();
        if (p.getStatus() == PaymentStatus.SUCCEEDED) return toResponse(p);

        var gateway = gatewayFactory.get(p.getProvider());
        gateway.capture(p);
        p = toPersisted(p);
        record(p.getId(), "CAPTURE", "OK", p.getAmountMinor(), null, "gateway.capture", null);
        publisher.publishCaptured(new PaymentCapturedEvent(
                p.getId(), p.getBookingId(), p.getAmountMinor(), p.getCurrency(), OffsetDateTime.now(ZoneOffset.UTC)
        ));
        return toResponse(p);
    }

    @Transactional
    public PaymentResponse refund(UUID paymentId, RefundRequest req) {
        var p = payments.findById(paymentId).orElseThrow();

        var gateway = gatewayFactory.get(p.getProvider());
        gateway.refund(p, req.amountMinor(), req.reason());
        p = toPersisted(p);
        record(p.getId(), "REFUND", "OK", req.amountMinor(), req.reason(), "gateway.refund", null);
        publisher.publishRefunded(new PaymentRefundedEvent(
                p.getId(), p.getBookingId(), req.amountMinor(),
                req.reason(), OffsetDateTime.now(ZoneOffset.UTC)
        ));
        return toResponse(p);
    }

    @Transactional(readOnly = true)
    public PaymentResponse get(UUID paymentId) {
        return toResponse(payments.findById(paymentId).orElseThrow());
    }

    @Transactional
    public void webhook(String providerHeader, String signature, String body) {
        // pick provider by header value; in prod, map to PaymentProvider.
        PaymentGateway gateway = switch (providerHeader == null ? "" : providerHeader.toUpperCase()) {
            case "RAZORPAY" -> gatewayFactory.get(PaymentProvider.RAZORPAY);
            case "STRIPE"   -> gatewayFactory.get(PaymentProvider.STRIPE);
            default         -> gatewayFactory.get(PaymentProvider.LOCAL);
        };
        String eventType = gateway.validateAndParseWebhook(signature, body);
        // You can deserialize body to identify paymentId/bookingId and mutate state if needed.
        // For now, just record:
        // NOOP persistence; extend here if your provider uses webhooks for finalization.
        // Keep idempotency by checking existing PaymentTransaction of same provider_event.
    }
}
