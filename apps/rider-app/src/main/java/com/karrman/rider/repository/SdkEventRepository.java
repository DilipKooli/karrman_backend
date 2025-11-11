package com.karrman.rider.repository;

import com.karrman.rider.domain.SdkEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SdkEventRepository extends JpaRepository<SdkEvent, UUID> {
    List<SdkEvent> findByActorId(UUID actorId);
    List<SdkEvent> findByBookingId(UUID bookingId);
}
