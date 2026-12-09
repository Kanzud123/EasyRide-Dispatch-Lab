package easyride.application;

import easyride.domain.*;
import easyride.fare.FareOption;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Set;
public record BookingRequest(String customerId, Stop pickup, Stop destination,
                             String strategy, Set<FareOption> options) {
    public BookingRequest {
        customerId = Checks.text(customerId, "Customer");
        Objects.requireNonNull(pickup); Objects.requireNonNull(destination);
        Checks.require(!pickup.equals(destination), "Choose different pickup and destination stops.");
        options = Set.copyOf(options);
    }
    private static final double ROAD_FACTOR = 1.3;
    /** Calculated by the system: straight-line distance between the stops, adjusted for roads. */
    public BigDecimal distanceKm() {
        double km = Math.max(0.1, pickup.point().distanceKm(destination.point()) * ROAD_FACTOR);
        return BigDecimal.valueOf(km).setScale(2, RoundingMode.HALF_UP);
    }
}
