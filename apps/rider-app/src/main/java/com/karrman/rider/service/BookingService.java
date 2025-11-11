////package com.karrman.rider.service;
////
////import com.karrman.rider.domain.Booking;
////import com.karrman.rider.domain.Quote;
////import com.karrman.rider.repository.BookingRepository;
////import com.karrman.rider.repository.QuoteRepository;
////import org.springframework.stereotype.Service;
////
////import java.math.BigDecimal;
////import java.time.Instant;
////import java.util.UUID;
////
////@Service
////public class BookingService {
////
////    private final BookingRepository bookingRepository;
////    private final QuoteRepository quoteRepository;
////
////    public BookingService(BookingRepository bookingRepository, QuoteRepository quoteRepository) {
////        this.bookingRepository = bookingRepository;
////        this.quoteRepository = quoteRepository;
////    }
////
//////    public Booking createBooking(UUID quoteId, String paymentMethodId) {
//////        Quote quote = quoteRepository.findById(quoteId)
//////                .orElseThrow(() -> new RuntimeException("Quote not found"));
//////
//////        Booking booking = new Booking();
//////        booking.setQuoteId(quoteId);
//////        booking.setTransactionId(UUID.randomUUID().toString());
//////        booking.setStatus("CONFIRMED");
//////        booking.setStartTime(Instant.now());
//////        booking.setProviderId(quote.getProviderId());
//////        booking.setProviderName(quote.getProviderName());
//////        booking.setFare(quote.getEstimatedFare() != null ? quote.getEstimatedFare() : BigDecimal.ZERO);
//////        booking.setCurrency("INR");
//////        booking.setPaymentMethodId(paymentMethodId);
//////        booking.setCreatedAt(Instant.now());
//////
//////        return bookingRepository.save(booking);
//////    }
////
////    public Booking createBooking(UUID quoteId, String paymentMethodId) {
////        Quote quote = quoteRepository.findById(quoteId)
////                .orElseThrow(() -> new RuntimeException("Quote not found"));
////
////        Booking booking = new Booking();
////        booking.setQuoteId(quote.getId()); // ✅ Store only UUID
////        booking.setTransactionId(UUID.randomUUID().toString());
////        booking.setStatus("CONFIRMED");
////        booking.setStartTime(Instant.now());
////        booking.setProviderId(quote.getProviderId());
////        booking.setProviderName(quote.getProviderName());
////        booking.setFare(quote.getEstimatedFare() != null ? quote.getEstimatedFare() : BigDecimal.ZERO);
////        booking.setCurrency("INR");
////        booking.setPaymentMethodId(paymentMethodId);
////        booking.setCreatedAt(Instant.now());
////
////        return bookingRepository.save(booking);
////    }
////
////
////    public Booking getBooking(UUID bookingId) {
////        return bookingRepository.findById(bookingId)
////                .orElseThrow(() -> new RuntimeException("Booking not found"));
////    }
////}
//
//package com.karrman.rider.service;
//
//import com.karrman.rider.domain.Booking;
//import com.karrman.rider.domain.Quote;
//import com.karrman.rider.domain.Rider;
//import com.karrman.rider.domain.SearchRequest;
//import com.karrman.rider.dto.BookingResponse;
//import com.karrman.rider.enums.BookingStatus;
//import com.karrman.rider.exception.BookingNotFoundException;
//import com.karrman.rider.exception.QuoteNotFoundException;
//import com.karrman.rider.repository.BookingRepository;
//import com.karrman.rider.repository.QuoteRepository;
//import org.hibernate.LazyInitializationException;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.slf4j.MDC;
//import org.springframework.dao.DataIntegrityViolationException;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.time.Instant;
//import java.util.Optional;
//import java.util.UUID;
//
//@Service
//public class BookingService {
//
//    private static final Logger log = LoggerFactory.getLogger(BookingService.class);
//
//    private final BookingRepository bookingRepository;
//    private final QuoteRepository quoteRepository;
//    DriverServiceClient driverServiceClient;
//    public BookingService(
//            BookingRepository bookingRepository,
//            QuoteRepository quoteRepository,
//            DriverServiceClient driverServiceClient
//    ) {
//        this.bookingRepository = bookingRepository;
//        this.quoteRepository = quoteRepository;
//        this.driverServiceClient = driverServiceClient;
//    }
//
//
//    /**
//     * Creates a booking safely from a valid quote.
//     * Returns BookingResponse DTO directly.
//     */
//    @Transactional
//    public BookingResponse createBooking(UUID quoteId, String paymentMethodId) {
//        MDC.put("quoteId", quoteId.toString());
//        try {
//            // Validate input
//            if (paymentMethodId == null || paymentMethodId.isBlank()) {
//                throw new IllegalArgumentException("Payment method must not be empty");
//            }
//
//            // Fetch Quote
//            Quote quote = quoteRepository.findById(quoteId)
//                    .orElseThrow(() -> new QuoteNotFoundException(quoteId));
//
//
//            // Check for existing booking
//            Optional<Booking> existing = bookingRepository.findByQuoteId(quoteId);
//            if (existing.isPresent()) {
//                log.info("⚠️ Booking already exists for quoteId={}, returning existing booking", quoteId);
//                return BookingResponse.from(existing.get());
//            }
//
//            // Create new booking
//            Booking booking = new Booking();
//            booking.setQuoteId(quoteId);
//            booking.setTransactionId(UUID.randomUUID().toString());
//            booking.setStatus(BookingStatus.CONFIRMED.name());
//            booking.setPaymentMethodId(paymentMethodId);
//            booking.setCreatedAt(Instant.now());
//            booking.setUpdatedAt(Instant.now());
//            booking.setStartTime(Instant.now());
//            booking.setCurrency("INR");
//
//            // Copy from Quote
//            booking.setProviderId(quote.getProviderId());
//            booking.setProviderName(quote.getProviderName());
//            booking.setFare(quote.getEstimatedFare() != null ? quote.getEstimatedFare() : BigDecimal.ZERO);
//
//             SearchRequest request = quote.getRequest();
//
//            UUID riderId = null;
//            if (request != null) {
//                try {
//                    booking.setFromLat(request.getFromLat());
//                    booking.setFromLon(request.getFromLon());
//                    booking.setToLat(request.getToLat());
//                    booking.setToLon(request.getToLon());
//                    booking.setPickupAddress(request.getFromLocation());
//                    booking.setDropAddress(request.getToLocation());
//                    booking.setDistance(request.getDistance());
//                    riderId = request.getRiderId();
//                    if (request.getRiderId() != null) {
//                        riderId = quote.getRequest().getRiderId();
//                    }
//                    booking.setRiderId(riderId);
//                } catch (Exception ex) {
//                    log.warn("⚠️ Partial mapping error for quoteId={}: {}", quoteId, ex.getMessage());
//                }
//            }
//
//
//            // Save booking
//            Booking saved;
//
//            try {
//                saved = bookingRepository.save(booking);
//            } catch (DataIntegrityViolationException ex) {
//                log.warn("Duplicate booking attempt detected for quoteId={}", quoteId);
//                saved = bookingRepository.findByQuoteId(quoteId)
//                        .orElseThrow(() -> new IllegalStateException(
//                                "Booking was concurrently created for quoteId=" + quoteId));
//                driverServiceClient.initRide(booking.getId(), booking.getRiderId());
//
//            }
//
//            return BookingResponse.from(saved);
//
//
//        } finally {
//            MDC.clear();
//        }
//    }
//
//    /**
//     * Retrieve an existing booking by ID, returns BookingResponse DTO.
//     */
//    @Transactional(readOnly = true)
//    public BookingResponse getBooking(UUID bookingId) {
//        Booking booking = bookingRepository.findById(bookingId)
//                .orElseThrow(() -> new BookingNotFoundException(bookingId));
//        return BookingResponse.from(booking);
//    }
//}


package com.karrman.rider.service;

import com.karrman.rider.domain.Booking;
import com.karrman.rider.domain.Quote;
import com.karrman.rider.domain.SearchRequest;
import com.karrman.rider.api.dto.BookingResponse;
import com.karrman.rider.enums.BookingStatus;
import com.karrman.rider.events.BookingEventPublisher;
import com.karrman.rider.exception.BookingNotFoundException;
import com.karrman.rider.exception.QuoteNotFoundException;
import com.karrman.rider.repository.BookingRepository;
import com.karrman.rider.repository.QuoteRepository;
import com.karrman.events.BookingCreatedEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);
    private final BookingRepository bookingRepository;
    private final QuoteRepository quoteRepository;
    private final DriverServiceClient driverServiceClient;

    @Autowired
    private BookingEventPublisher eventPublisher;
    public BookingService(
            BookingRepository bookingRepository,
            QuoteRepository quoteRepository,
            DriverServiceClient driverServiceClient
    ) {
        this.bookingRepository = bookingRepository;
        this.quoteRepository = quoteRepository;
        this.driverServiceClient = driverServiceClient;
    }

    /**
     * Creates a new booking from a valid quote.
     * On success, notifies the Driver-App via DriverServiceClient.
     */
    @Transactional
    public BookingResponse createBooking(UUID quoteId, String paymentMethodId) {
        MDC.put("quoteId", quoteId.toString());
        try {
            if (paymentMethodId == null || paymentMethodId.isBlank()) {
                throw new IllegalArgumentException("Payment method must not be empty");
            }

            // --- Fetch Quote ---
            Quote quote = quoteRepository.findById(quoteId)
                    .orElseThrow(() -> new QuoteNotFoundException(quoteId));

            // --- Check for existing Booking ---
            Optional<Booking> existing = bookingRepository.findByQuoteId(quoteId);
            if (existing.isPresent()) {
                log.info("⚠️ Booking already exists for quoteId={}, returning existing booking", quoteId);
                return BookingResponse.from(existing.get());
            }

            // --- Create new Booking ---
            Booking booking = new Booking();
            booking.setQuoteId(quoteId);
            booking.setTransactionId(UUID.randomUUID().toString());
            booking.setStatus(BookingStatus.CONFIRMED.name());
            booking.setPaymentMethodId(paymentMethodId);
            booking.setCreatedAt(Instant.now());
            booking.setUpdatedAt(Instant.now());
            booking.setStartTime(Instant.now());
            booking.setCurrency("INR");

            // Copy provider info and fare from Quote
            booking.setProviderId(quote.getProviderId());
            booking.setProviderName(quote.getProviderName());
            booking.setFare(quote.getEstimatedFare() != null ? quote.getEstimatedFare() : BigDecimal.ZERO);

            // --- Map from SearchRequest ---
            SearchRequest request = quote.getRequest();
            if (request != null) {
                try {
                    booking.setFromLat(request.getFromLat());
                    booking.setFromLon(request.getFromLon());
                    booking.setToLat(request.getToLat());
                    booking.setToLon(request.getToLon());
                    booking.setPickupAddress(request.getFromLocation());
                    booking.setDropAddress(request.getToLocation());
                    booking.setDistance(request.getDistance());
                    booking.setRiderId(request.getRiderId());
                } catch (Exception ex) {
                    log.warn("⚠️ Partial mapping error for quoteId={}: {}", quoteId, ex.getMessage());
                }
            }

            // --- Persist Booking ---
            Booking saved;
            try {
                saved = bookingRepository.save(booking);
                BookingCreatedEvent event = new BookingCreatedEvent(
                        saved.getId(),
                        saved.getRiderId(),
                        saved.getProviderId(),
                        saved.getProviderName(),
                        saved.getFare(),
                        saved.getCurrency(),
                        saved.getFromLat(),
                        saved.getFromLon(),
                        saved.getToLat(),
                        saved.getToLon(),
                        OffsetDateTime.now()
                );
                eventPublisher.publishBookingCreated(event);
                log.info("✅ Booking created successfully: bookingId={}", saved.getId());
            } catch (DataIntegrityViolationException ex) {
                log.warn("Duplicate booking attempt detected for quoteId={}", quoteId);
                saved = bookingRepository.findByQuoteId(quoteId)
                        .orElseThrow(() -> new IllegalStateException(
                                "Booking was concurrently created for quoteId=" + quoteId));
            }

            // --- Notify Driver-App ---
            if (saved.getRiderId() != null) {
                driverServiceClient.initRide(
                        new DriverServiceClient.InitRidePayload(
                                saved.getId(),
                                saved.getRiderId(),
                                null,   // driverId (assigned later)
                                null,   // vehicleId
                                null,   // routeCode
                                saved.getProviderId()
                        )
                );
                log.info("📡 Notified Driver-App for bookingId={} riderId={}", saved.getId(), saved.getRiderId());
            } else {
                log.warn("⚠️ RiderId is null for bookingId={}, skipping driver notification", saved.getId());
            }

            return BookingResponse.from(saved);

        } finally {
            MDC.clear();
        }
    }

    /**
     * Retrieves an existing booking by ID.
     */
    @Transactional(readOnly = true)
    public BookingResponse getBooking(UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
        return BookingResponse.from(booking);
    }
}