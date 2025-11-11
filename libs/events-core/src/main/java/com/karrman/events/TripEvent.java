// libs/events-core/src/main/java/com/karrman/events/TripEvent.java
package com.karrman.events;

import java.util.UUID;

public interface TripEvent {
    UUID tripId();
    UUID bookingId();
    UUID riderId();
    String providerId();
}
