package easyride.application;

import easyride.auth.Role;
import easyride.auth.SessionHandle;
import easyride.auth.SessionManager;
import easyride.domain.*;
import easyride.port.ReportWriter;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/** Decorator-style guard: every operation checks the login session and the role before delegating. */
public final class AuthenticatedDispatch implements DispatchOperations {
    private static final Map<Role, AccessPolicy> POLICIES = Map.of(
            Role.DISPATCHER, new DispatcherAccess(), Role.RIDER, new RiderAccess(), Role.DRIVER, new DriverAccess());
    private final RideService delegate;
    private final ReportWriter reports;
    private final SessionManager sessions;
    private final SessionHandle handle;
    public AuthenticatedDispatch(RideService delegate, ReportWriter reports, SessionManager sessions, SessionHandle handle) {
        this.delegate = delegate; this.reports = reports; this.sessions = sessions; this.handle = handle;
    }
    private <T> T call(Supplier<T> task) { return sessions.use(handle, task); }
    private AccessPolicy policy() { return POLICIES.get(handle.operator().role()); }
    private DashboardSnapshot visible() { return policy().visible(delegate.snapshot(), handle.operator()); }
    private Trip find(DashboardSnapshot data, String id) {
        return data.trips().stream().filter(t -> t.id().equals(id)).findFirst().orElseThrow(() -> new RuleViolation("Trip not found."));
    }
    private <T> T ride(String tripId, Supplier<T> task) {
        return call(() -> { policy().requireRide(handle.operator(), find(delegate.snapshot(), tripId).customerId()); return task.get(); });
    }
    private <T> T booking(BookingRequest request, Supplier<T> task) {
        return call(() -> { policy().requireRide(handle.operator(), request.customerId()); return task.get(); });
    }
    public List<String> strategies() { return call(delegate::strategies); }
    public List<String> paymentMethods() { return call(delegate::paymentMethods); }
    public Runnable subscribe(TripObserver observer) {
        return call(() -> delegate.subscribe(trip -> Optional.of(trip)
                .filter(t -> policy().canSee(handle.operator(), t) && sessions.isActive(handle))
                .ifPresent(observer::tripChanged)));
    }
    public DashboardSnapshot snapshot() { return call(this::visible); }
    public BookingPreview preview(BookingRequest request) { return booking(request, () -> delegate.preview(request)); }
    public Trip book(BookingRequest request) { return booking(request, () -> delegate.book(request)); }
    public Trip accept(String id) {
        return call(() -> {
            Checks.require(handle.operator().role() == Role.DRIVER, "Only the assigned driver can accept this trip.");
            return delegate.accept(id, handle.operator().driverId());
        });
    }
    public Trip complete(String id, String method, String number) { return ride(id, () -> delegate.complete(id, method, number)); }
    public Trip cancel(String id) { return ride(id, () -> delegate.cancel(id)); }
    public Driver registerDriver(String name, double rating, GeoPoint point) {
        return call(() -> { policy().requireFleetManagement(); return delegate.registerDriver(name, rating, point); });
    }
    public Path exportTrips() { return call(() -> reports.trips(visible().trips())); }
    public Path receipt(String id) {
        return call(() -> { DashboardSnapshot data = visible(); return reports.receipt(find(data, id), data); });
    }
}
