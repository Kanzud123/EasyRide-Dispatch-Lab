package easyride.matching;

import easyride.domain.Driver;
import easyride.domain.GeoPoint;
import java.util.Comparator;
import java.util.List;
public final class NearestDriverStrategy implements DriverMatchingStrategy {
    public String name() { return "Nearest pickup"; }
    public String explanation() { return "Pickup distance ascending; ties use rating descending, then driver ID."; }
    public List<DriverCandidate> rank(GeoPoint pickup, List<Driver> drivers) {
        return drivers.stream().filter(Driver::available)
                .map(d -> new DriverCandidate(d, pickup.distanceKm(d.point())))
                .sorted(Comparator.comparingDouble(DriverCandidate::pickupKm)
                        .thenComparing(Comparator.comparingDouble((DriverCandidate c) -> c.driver().rating()).reversed())
                        .thenComparing(c -> c.driver().id())).toList();
    }
}
