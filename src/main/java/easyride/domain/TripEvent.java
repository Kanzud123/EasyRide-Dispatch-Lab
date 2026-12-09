package easyride.domain;

import java.time.Instant;
public record TripEvent(String tripId, String action, TripStatus status, Instant at) {}
