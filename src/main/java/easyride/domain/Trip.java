package easyride.domain;

import java.math.BigDecimal;
import java.time.Instant;
public record Trip(String id, String customerId, String customerName, String driverId,
                   String driverName, Stop pickup, Stop destination, BigDecimal distanceKm,
                   String strategy, String fareBreakdown, Money fare, TripStatus status,
                   Instant createdAt, Instant updatedAt) {}
