package easyride.matching;

import easyride.domain.Driver;
import easyride.domain.GeoPoint;
import java.util.Comparator;
import java.util.List;
public final class HighestRatedDriverStrategy implements DriverMatchingStrategy {
    public String name() { return "Highest rating"; }
    public String explanation() { return "Rating descending; ties use pickup distance ascending, then driver ID."; }
    public List<DriverCandidate> rank(GeoPoint pickup, List<Driver> drivers) {
        return drivers.stream().filter(Driver::available)
                .map(d -> new DriverCandidate(d, pickup.distanceKm(d.point())))
                .sorted(Comparator.comparingDouble((DriverCandidate c) -> c.driver().rating()).reversed()
                        .thenComparingDouble(DriverCandidate::pickupKm)
                        .thenComparing(c -> c.driver().id())).toList();
    }
}
