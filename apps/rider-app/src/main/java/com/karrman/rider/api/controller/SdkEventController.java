package com.karrman.rider.api.controller;

import com.karrman.rider.domain.SdkEvent;
import com.karrman.rider.service.SdkEventService;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/sdk/event")
@Tag(name = "SDK Events", description = "Log and query SDK events")
public class SdkEventController {

    private final SdkEventService sdkEventService;
    public SdkEventController(SdkEventService sdkEventService) {
        this.sdkEventService = sdkEventService;
    }

    @PostMapping
    @Operation(summary = "Log event", description = "Logs an SDK event")
    public ResponseEntity<SdkEvent> logEvent(@RequestBody SdkEvent event) {
        return ResponseEntity.ok(sdkEventService.logEvent(event));
    }

    @GetMapping("/actor/{actorId}")
    @Operation(summary = "List actor events", description = "Lists events for an actor")
    public ResponseEntity<List<SdkEvent>> getActorEvents(@PathVariable UUID actorId) {
        return ResponseEntity.ok(sdkEventService.getEventsForActor(actorId));
    }

    @GetMapping("/booking/{bookingId}")
    @Operation(summary = "List booking events", description = "Lists events for a booking")
    public ResponseEntity<List<SdkEvent>> getBookingEvents(@PathVariable UUID bookingId) {
        return ResponseEntity.ok(sdkEventService.getEventsForBooking(bookingId));
    }
}
