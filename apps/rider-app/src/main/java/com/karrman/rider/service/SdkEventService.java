package com.karrman.rider.service;

import com.karrman.rider.domain.SdkEvent;
import com.karrman.rider.repository.SdkEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class SdkEventService {

    private final SdkEventRepository repository;

    public SdkEventService(SdkEventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public SdkEvent logEvent(SdkEvent event) {
        event.setCreatedAt(Instant.now());
        return repository.save(event);
    }

    public List<SdkEvent> getEventsForActor(UUID actorId) {
        return repository.findByActorId(actorId);
    }

    public List<SdkEvent> getEventsForBooking(UUID bookingId) {
        return repository.findByBookingId(bookingId);
    }
}
