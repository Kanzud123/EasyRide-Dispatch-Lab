package easyride.application;

import easyride.auth.Operator;
import easyride.domain.Trip;
import java.util.List;

final class DriverAccess implements AccessPolicy {
    public boolean canSee(Operator operator, Trip trip) { return trip.driverId().equals(operator.driverId()); }
    public DashboardSnapshot visible(DashboardSnapshot all, Operator operator) {
        return all.forTrips(t -> canSee(operator, t), List.of(),
                all.drivers().stream().filter(d -> d.id().equals(operator.driverId())).toList());
    }
}
