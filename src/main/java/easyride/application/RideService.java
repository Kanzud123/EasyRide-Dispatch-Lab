package easyride.application;

import easyride.domain.*;
import easyride.fare.FarePolicy;
import easyride.matching.DriverMatchingStrategy;
import easyride.payment.PaymentMethod;
import easyride.port.*;
import easyride.state.TripLifecycle;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/** Use cases own transaction boundaries; the Swing view never changes domain data directly. */
public final class RideService implements RideOperations {
    private final UnitOfWork database;
    private final FarePolicy fares;
    private final TripLifecycle lifecycle;
    private final Map<String, DriverMatchingStrategy> strategies;
    private final Map<String, PaymentMethod> payments;
    private final List<TripObserver> observers = new CopyOnWriteArrayList<>();
    private final Clock clock;
    private final Supplier<String> ids;
    public RideService(UnitOfWork database, FarePolicy fares, TripLifecycle lifecycle,
                       List<DriverMatchingStrategy> strategies, List<PaymentMethod> payments, Clock clock, Supplier<String> ids) {
        this.database = database; this.fares = fares; this.lifecycle = lifecycle;
        this.strategies = strategies.stream().collect(Collectors.toUnmodifiableMap(DriverMatchingStrategy::name, s -> s));
        this.payments = payments.stream().collect(Collectors.toUnmodifiableMap(PaymentMethod::name, p -> p));
        this.clock = clock; this.ids = ids;
    }
    public List<String> paymentMethods() { return payments.keySet().stream().sorted().toList(); }
    public Runnable subscribe(TripObserver observer) {
        observers.add(observer);
        return () -> observers.remove(observer);
    }
    private Trip announce(Trip trip) { observers.forEach(o -> o.tripChanged(trip)); return trip; }
    public List<String> strategies() { return strategies.keySet().stream().sorted().toList(); }
    public DashboardSnapshot snapshot() {
        return database.execute(s -> new DashboardSnapshot(s.customers(), s.drivers(), s.trips(), s.payments(), s.events()));
    }
    private Customer customer(CustomerRepository customers, String id) {
        return customers.customer(id).orElseThrow(() -> new RuleViolation("Customer not found."));
    }
    private Trip trip(TripRepository trips, String id) {
        return trips.trip(id).orElseThrow(() -> new RuleViolation("Trip not found."));
    }
    private BookingPreview preview(Store s, BookingRequest request) {
        customer(s, request.customerId());
        DriverMatchingStrategy strategy = Optional.ofNullable(strategies.get(request.strategy()))
                .orElseThrow(() -> new RuleViolation("Unknown matching strategy."));
        return new BookingPreview(fares.quote(request.distanceKm(), request.options()),
                strategy.rank(request.pickup().point(), s.drivers().stream().filter(Driver::hasLogin).toList()), strategy.explanation());
    }
    public BookingPreview preview(BookingRequest request) { return database.execute(s -> preview(s, request)); }
    public Trip book(BookingRequest request) {
        return announce(database.execute(s -> {
            Customer customer = customer(s, request.customerId());
            Checks.require(!s.hasActiveTrip(customer.id()), "This customer already has an active trip.");
            BookingPreview preview = preview(s, request);
            Driver driver = preview.candidates().stream().findFirst().orElseThrow(() ->
                    new RuleViolation("No available driver with a login. Try again when a registered driver is free.")).driver();
            Instant now = clock.instant();
            Trip trip = new Trip("T-" + ids.get(), customer.id(), customer.name(), driver.id(), driver.name(),
                    request.pickup(), request.destination(), request.distanceKm(), request.strategy(),
                    preview.fare().breakdown(), preview.fare().total(), TripStatus.REQUESTED, now, now);
            s.addTrip(trip);
            s.addEvent(new TripEvent(trip.id(), "BOOK", trip.status(), now));
            return trip;
        }));
    }
    private Trip transition(String id, TripAction action, BiConsumer<Store, Trip> effect) {
        return announce(database.execute(s -> {
            Trip current = trip(s, id);
            TripStatus target = lifecycle.apply(current.status(), action);
            effect.accept(s, current);
            Instant now = clock.instant();
            s.changeStatus(id, current.status(), target, now);
            s.addEvent(new TripEvent(id, action.name(), target, now));
            return trip(s, id);
        }));
    }
    public Trip accept(String id, String driverId) {
        return transition(id, TripAction.ACCEPT, (s, t) ->
                Checks.require(t.driverId().equals(driverId), "Only the assigned driver can accept this trip."));
    }
    public Trip cancel(String id) { return transition(id, TripAction.CANCEL, (s, t) -> {}); }
    public Trip complete(String id, String paymentMethod, String mobileNumber) {
        PaymentMethod method = Optional.ofNullable(payments.get(paymentMethod))
                .orElseThrow(() -> new RuleViolation("Choose Cash, bKash or Upay."));
        return transition(id, TripAction.COMPLETE, (s, trip) -> s.addPayment(method.pay(trip, mobileNumber, clock.instant())));
    }
    public Driver registerDriver(String name, double rating, GeoPoint point) {
        Driver driver = new Driver("D-" + ids.get(), name, rating, point, true);
        return database.execute(s -> { s.addDriver(driver); return driver; });
    }
}
