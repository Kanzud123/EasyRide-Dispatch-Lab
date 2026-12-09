package easyride;


import easyride.domain.*;
import easyride.matching.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MatchingTest {
    private final GeoPoint origin = new GeoPoint(0, 0);
    private Driver driver(String id, double rating, double longitude, boolean available) {
        return new Driver(id, id, rating, new GeoPoint(0, longitude), available);
    }
    @Test void haversineHasKnownOneDegreeDistance() {
        assertEquals(111.195, origin.distanceKm(new GeoPoint(0, 1)), 0.001);
        assertEquals(0, origin.distanceKm(origin), 0.000001);
    }
    @Test void nearestAndHighestRatingCanChooseDifferentDrivers() {
        var drivers = List.of(driver("near", 4.5, 0.001, true), driver("rated", 4.9, 0.02, true));
        assertEquals("near", new NearestDriverStrategy().rank(origin, drivers).get(0).driver().id());
        assertEquals("rated", new HighestRatedDriverStrategy().rank(origin, drivers).get(0).driver().id());
    }
    @Test void bothStrategiesExcludeBusyDriversAndAcceptEmptyLists() {
        for (var strategy : List.of(new NearestDriverStrategy(), new HighestRatedDriverStrategy())) {
            assertTrue(strategy.rank(origin, List.of(driver("busy", 5, 0, false))).isEmpty());
            assertTrue(strategy.rank(origin, List.of()).isEmpty());
        }
    }
    @Test void nearestTieUsesRatingThenId() {
        var drivers = List.of(driver("B", 5, 0.01, true), driver("C", 4, 0.01, true), driver("A", 5, 0.01, true));
        assertEquals(List.of("A", "B", "C"), new NearestDriverStrategy().rank(origin, drivers).stream().map(c -> c.driver().id()).toList());
    }
    @Test void ratingTieUsesDistanceThenId() {
        var drivers = List.of(driver("B", 5, 0.01, true), driver("C", 5, 0.02, true), driver("A", 5, 0.01, true));
        assertEquals(List.of("A", "B", "C"), new HighestRatedDriverStrategy().rank(origin, drivers).stream().map(c -> c.driver().id()).toList());
    }
}
