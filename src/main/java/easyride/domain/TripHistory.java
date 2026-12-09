package easyride.domain;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

/** Iterator pattern: walks only the matching trips without exposing how they are stored. */
public final class TripHistory implements Iterable<Trip> {
    private final List<Trip> trips;
    private final Predicate<Trip> filter;
    public TripHistory(List<Trip> trips, Predicate<Trip> filter) { this.trips = List.copyOf(trips); this.filter = filter; }
    @Override public Iterator<Trip> iterator() {
        return new Iterator<>() {
            private int index = seek(0);
            private int seek(int from) {
                int position = from;
                while (position < trips.size() && !filter.test(trips.get(position))) { position++; }
                return position;
            }
            @Override public boolean hasNext() { return index < trips.size(); }
            @Override public Trip next() {
                Checks.require(hasNext(), "No more trips.");
                Trip current = trips.get(index);
                index = seek(index + 1);
                return current;
            }
        };
    }
}
