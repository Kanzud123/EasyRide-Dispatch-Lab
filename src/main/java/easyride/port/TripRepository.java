package easyride.port;

import easyride.domain.Trip;
import easyride.domain.TripEvent;
import easyride.domain.TripStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
public interface TripRepository {
    List<Trip> trips();
    Optional<Trip> trip(String id);
    boolean hasActiveTrip(String customerId);
    void addTrip(Trip trip);
    void changeStatus(String id, TripStatus expected, TripStatus target, Instant at);
    void addEvent(TripEvent event);
    List<TripEvent> events();
}
