package easyride.application;

import java.nio.file.Path;
import easyride.domain.Trip;
public interface DispatchOperations extends RideOperations {
    Trip accept(String tripId);
    Path exportTrips();
    Path receipt(String tripId);
}
