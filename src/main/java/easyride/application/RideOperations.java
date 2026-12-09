package easyride.application;

import easyride.domain.*;
import java.util.List;
public interface RideOperations {
    List<String> strategies();
    List<String> paymentMethods();
    /** Returns an action that removes the observer again. */
    Runnable subscribe(TripObserver observer);
    DashboardSnapshot snapshot();
    BookingPreview preview(BookingRequest request);
    Trip book(BookingRequest request);
    Trip complete(String id, String paymentMethod, String mobileNumber);
    Trip cancel(String id);
    Driver registerDriver(String name, double rating, GeoPoint point);
}
