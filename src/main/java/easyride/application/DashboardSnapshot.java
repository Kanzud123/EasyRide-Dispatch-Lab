package easyride.application;

import easyride.domain.*;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
public record DashboardSnapshot(List<Customer> customers, List<Driver> drivers, List<Trip> trips,
                                List<Payment> payments, List<TripEvent> events) {
    public DashboardSnapshot {
        customers = List.copyOf(customers); drivers = List.copyOf(drivers); trips = List.copyOf(trips);
        payments = List.copyOf(payments); events = List.copyOf(events);
    }
    public long completed() { return trips.stream().filter(t -> t.status() == TripStatus.COMPLETED).count(); }
    DashboardSnapshot forTrips(Predicate<Trip> include, List<Customer> visibleCustomers, List<Driver> visibleDrivers) {
        List<Trip> visibleTrips = trips.stream().filter(include).toList();
        Set<String> ids = visibleTrips.stream().map(Trip::id).collect(Collectors.toSet());
        return new DashboardSnapshot(visibleCustomers, visibleDrivers, visibleTrips,
                payments.stream().filter(p -> ids.contains(p.tripId())).toList(),
                events.stream().filter(e -> ids.contains(e.tripId())).toList());
    }
    public Money revenue() {
        return new Money(payments.stream().mapToLong(p -> p.amount().poisha()).sum());
    }
}
