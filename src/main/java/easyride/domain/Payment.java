package easyride.domain;

import java.time.Instant;
public record Payment(String tripId, String customerId, String method, String reference, Money amount, Instant at) {}
