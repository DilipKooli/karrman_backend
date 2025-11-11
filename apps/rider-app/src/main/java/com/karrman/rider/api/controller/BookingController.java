////package com.karrman.rider.controller;
////
////import com.karrman.rider.domain.Booking;
////import com.karrman.rider.service.BookingService;
////import org.springframework.http.ResponseEntity;
////import org.springframework.web.bind.annotation.*;
////
////import java.util.Map;
////import java.util.UUID;
////
////@RestController
////@RequestMapping("/booking")
////public class BookingController {
////
////    private final BookingService bookingService;
////
////    public BookingController(BookingService bookingService) {
////        this.bookingService = bookingService;
////    }
////
////    @PostMapping("/create/{quoteId}")
////    public ResponseEntity<Map<String, Object>> createBooking(
////            @PathVariable UUID quoteId,
////            @RequestParam(required = false) String paymentMethodId) {
////
////        Booking booking = bookingService.createBooking(quoteId, paymentMethodId);
////        return ResponseEntity.ok(Map.of(
////                "bookingId", booking.getId(),
////                "status", booking.getStatus(),
////                "providerId", booking.getProviderId(),
////                "providerName", booking.getProviderName()
////        ));
////    }
////
////    @GetMapping("/{bookingId}")
////    public ResponseEntity<Booking> getBooking(@PathVariable UUID bookingId) {
////        return ResponseEntity.ok(bookingService.getBooking(bookingId));
////    }
////}
//
//
//package com.karrman.rider.controller;
//
//import com.karrman.rider.domain.Booking;
//import com.karrman.rider.service.BookingService;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Map;
//import java.util.Optional;
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/booking")
//public class BookingController {
//
//    private static final Logger log = LoggerFactory.getLogger(BookingController.class);
//
//    private final BookingService bookingService;
//
//    public BookingController(BookingService bookingService) {
//        this.bookingService = bookingService;
//    }
//
//    /**
//     * ✅ Create a new Booking from a Quote
//     * Example: POST /booking/create/{quoteId}?paymentMethodId=CASH
//     */
//    @PostMapping("/create/{quoteId}")
//    public ResponseEntity<?> createBooking(
//            @PathVariable String quoteId,
//            @RequestParam(required = false) String paymentMethodId) {
//
//        log.info("🎯 Creating booking from quoteId={} using paymentMethod={}", quoteId, paymentMethodId);
//
//        try {
//            UUID quoteUUID = UUID.fromString(quoteId);
//
//            Booking booking = bookingService.createBooking(quoteUUID, paymentMethodId);
//
//            if (booking == null) {
//                log.warn("⚠️ Booking creation failed for quoteId={} (quote not found or invalid)", quoteId);
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                        .body(Map.of("error", "Booking creation failed — invalid or missing quote"));
//            }
//
//            Map<String, Object> response = Map.of(
//                    "message", "Booking created successfully",
//                    "bookingId", booking.getId(),
//                    "status", booking.getStatus(),
//                    "providerId", booking.getProviderId(),
//                    "providerName", booking.getProviderName(),
//                    "riderId", booking.getRiderId(),
//                    "fare", booking.getFare(),
//                    "currency", booking.getCurrency(),
//                    "pickupAddress", booking.getPickupAddress(),
//                    "dropAddress", booking.getDropAddress(),
//                    "distance", booking.getDistance(),
//                    "createdAt", booking.getCreatedAt()
//            );
//
//            log.info("✅ Booking created successfully with ID={}", booking.getId());
//            return ResponseEntity.status(HttpStatus.CREATED).body(response);
//
//        } catch (IllegalArgumentException e) {
//            log.error("🚫 Invalid UUID format for quoteId={}", quoteId, e);
//            return ResponseEntity.badRequest().body(Map.of("error", "Invalid quoteId format"));
//        } catch (Exception e) {
//            log.error("💥 Exception while creating booking for quoteId={}", quoteId, e);
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(Map.of("error", "Unexpected error creating booking", "details", e.getMessage()));
//        }
//    }
//
//    /**
//     * ✅ Retrieve an existing booking by ID
//     * Example: GET /booking/{bookingId}
//     */
//    @GetMapping("/{bookingId}")
//    public ResponseEntity<?> getBooking(@PathVariable String bookingId) {
//        log.info("🔍 Fetching booking details for bookingId={}", bookingId);
//
//        try {
//            UUID bookingUUID = UUID.fromString(bookingId);
//            Optional<Booking> bookingOpt = Optional.ofNullable(bookingService.getBooking(bookingUUID));
//
//            if (bookingOpt.isEmpty()) {
//                log.warn("⚠️ Booking not found for ID={}", bookingId);
//                return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                        .body(Map.of("error", "Booking not found"));
//            }
//
//            Booking booking = bookingOpt.get();
//
//            Map<String, Object> response = Map.of(
//                    "bookingId", booking.getId(),
//                    "quoteId", booking.getQuoteId(),
//                    "riderId", booking.getRiderId(),
//                    "status", booking.getStatus(),
//                    "providerId", booking.getProviderId(),
//                    "providerName", booking.getProviderName(),
//                    "fare", booking.getFare(),
//                    "currency", booking.getCurrency(),
//                    "distance", booking.getDistance(),
//                    "pickupAddress", booking.getPickupAddress(),
//                    "dropAddress", booking.getDropAddress(),
//                    "startTime", booking.getStartTime(),
//                    "createdAt", booking.getCreatedAt(),
//                    "updatedAt", booking.getUpdatedAt()
//            );
//
//            log.info("📦 Booking fetched successfully: {}", bookingId);
//            return ResponseEntity.ok(response);
//
//        } catch (IllegalArgumentException e) {
//            log.error("🚫 Invalid UUID format for bookingId={}", bookingId, e);
//            return ResponseEntity.badRequest().body(Map.of("error", "Invalid bookingId format"));
//        } catch (Exception e) {
//            log.error("💥 Error fetching booking details for ID={}", bookingId, e);
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(Map.of("error", "Unexpected error fetching booking details", "details", e.getMessage()));
//        }
//    }
//}

//
//package com.karrman.rider.controller;
//
//import com.karrman.rider.dto.BookingResponse;
//import com.karrman.rider.exception.BookingNotFoundException;
//import com.karrman.rider.exception.QuoteNotFoundException;
//import com.karrman.rider.service.BookingService;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/booking")
//public class BookingController {
//
//    private static final Logger log = LoggerFactory.getLogger(BookingController.class);
//
//    private final BookingService bookingService;
//
//    public BookingController(BookingService bookingService) {
//        this.bookingService = bookingService;
//    }
//
//    /**
//     * ✅ Create a new Booking from a Quote
//     * POST /booking/create/{quoteId}?paymentMethodId=CASH
//     */
//    @PostMapping("/create/{quoteId}")
//    public ResponseEntity<BookingResponse> createBooking(
//            @PathVariable String quoteId,
//            @RequestParam(required = false) String paymentMethodId) {
//
//        log.info("🎯 Creating booking from quoteId={} using paymentMethod={}", quoteId, paymentMethodId);
//
//        try {
//            UUID quoteUUID = UUID.fromString(quoteId);
//
//            BookingResponse bookingResponse = bookingService
//                    .createBooking(quoteUUID, paymentMethodId); // returns DTO now
//
//            log.info("✅ Booking created successfully with ID={}", bookingResponse.id());
//            return ResponseEntity.status(HttpStatus.CREATED).body(bookingResponse);
//
//        } catch (IllegalArgumentException e) {
//            log.error("🚫 Invalid UUID format for quoteId={}", quoteId, e);
//            return ResponseEntity.badRequest()
//                    .body(null);
//        } catch (QuoteNotFoundException e) {
//            log.warn("⚠️ Quote not found for ID={}", quoteId);
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
//        } catch (Exception e) {
//            log.error("💥 Exception while creating booking for quoteId={}", quoteId, e);
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
//        }
//    }
//
//    /**
//     * ✅ Retrieve an existing booking by ID
//     * GET /booking/{bookingId}
//     */
//    @GetMapping("/{bookingId}")
//    public ResponseEntity<BookingResponse> getBooking(@PathVariable String bookingId) {
//
//        log.info("🔍 Fetching booking details for bookingId={}", bookingId);
//
//        try {
//            UUID bookingUUID = UUID.fromString(bookingId);
//
//            BookingResponse bookingResponse = bookingService.getBooking(bookingUUID);
//
//            log.info("📦 Booking fetched successfully: {}", bookingId);
//            return ResponseEntity.ok(bookingResponse);
//
//        } catch (IllegalArgumentException e) {
//            log.error("🚫 Invalid UUID format for bookingId={}", bookingId, e);
//            return ResponseEntity.badRequest().body(null);
//        } catch (BookingNotFoundException e) {
//            log.warn("⚠️ Booking not found for ID={}", bookingId);
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
//        } catch (Exception e) {
//            log.error("💥 Error fetching booking details for ID={}", bookingId, e);
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
//        }
//    }
//}


package com.karrman.rider.api.controller;

import com.karrman.rider.api.dto.BookingResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.karrman.rider.exception.BookingNotFoundException;
import com.karrman.rider.exception.QuoteNotFoundException;
import com.karrman.rider.service.BookingService;
import com.karrman.rider.service.DriverServiceClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/booking")
@Tag(name = "Booking", description = "Booking creation and retrieval")
public class BookingController {

    private static final Logger log = LoggerFactory.getLogger(BookingController.class);

    private final BookingService bookingService;
    private final DriverServiceClient driverServiceClient;

    public BookingController(BookingService bookingService, DriverServiceClient driverServiceClient) {
        this.bookingService = bookingService;
        this.driverServiceClient = driverServiceClient;
    }

    /**
     * ✅ Create a new Booking from a Quote
     * POST /booking/create/{quoteId}?paymentMethodId=CASH
     */
    @PostMapping("/create/{quoteId}")
    @Operation(summary = "Create booking from quote", description = "Creates a new booking from a quote with optional payment method")
    public ResponseEntity<BookingResponse> createBooking(
            @PathVariable String quoteId,
            @RequestParam(required = false) String paymentMethodId) {

        log.info("🎯 Creating booking from quoteId={} using paymentMethod={}", quoteId, paymentMethodId);

        try {
            UUID quoteUUID = UUID.fromString(quoteId);

            BookingResponse bookingResponse =
                    bookingService.createBooking(quoteUUID, paymentMethodId);

            log.info("✅ Booking created successfully with ID={}", bookingResponse.id());

            // --- 🔗 Step 2: Initialize driver trip asynchronously ---
            try {
                log.info("🚀 Notifying driver-app to init trip for booking {}", bookingResponse.id());
                driverServiceClient.initRide(
                        new DriverServiceClient.InitRidePayload(
                                bookingResponse.id(),
                                bookingResponse.riderId(),
                                null,      // driverId to be assigned later
                                null,      // vehicleId optional
                                null,      // routeCode optional
                                bookingResponse.providerId()   // provider mapping
                        )
                );
            } catch (Exception e) {
                log.warn("⚠️ Driver-app init failed for bookingId={} (non-blocking): {}",
                        bookingResponse.id(), e.getMessage());
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(bookingResponse);

        } catch (IllegalArgumentException e) {
            log.error("🚫 Invalid UUID format for quoteId={}", quoteId, e);
            return ResponseEntity.badRequest().body(null);
        } catch (QuoteNotFoundException e) {
            log.warn("⚠️ Quote not found for ID={}", quoteId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            log.error("💥 Exception while creating booking for quoteId={}", quoteId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * ✅ Retrieve an existing booking by ID
     * GET /booking/{bookingId}
     */
    @GetMapping("/{bookingId}")
    @Operation(summary = "Get booking", description = "Retrieves booking details by id")
    public ResponseEntity<BookingResponse> getBooking(@PathVariable String bookingId) {

        log.info("🔍 Fetching booking details for bookingId={}", bookingId);

        try {
            UUID bookingUUID = UUID.fromString(bookingId);

            BookingResponse bookingResponse = bookingService.getBooking(bookingUUID);

            log.info("📦 Booking fetched successfully: {}", bookingId);
            return ResponseEntity.ok(bookingResponse);

        } catch (IllegalArgumentException e) {
            log.error("🚫 Invalid UUID format for bookingId={}", bookingId, e);
            return ResponseEntity.badRequest().body(null);
        } catch (BookingNotFoundException e) {
            log.warn("⚠️ Booking not found for ID={}", bookingId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            log.error("💥 Error fetching booking details for ID={}", bookingId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}
