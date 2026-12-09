package easyride.application;

import easyride.auth.Operator;
import easyride.domain.Checks;
import easyride.domain.Trip;

final class RiderAccess implements AccessPolicy {
    public boolean canSee(Operator operator, Trip trip) { return trip.customerId().equals(operator.customerId()); }
    public DashboardSnapshot visible(DashboardSnapshot all, Operator operator) {
        return all.forTrips(t -> canSee(operator, t),
                all.customers().stream().filter(c -> c.id().equals(operator.customerId())).toList(), all.drivers());
    }
    public void requireRide(Operator operator, String customerId) {
        Checks.require(operator.customerId().equals(customerId), "You can only manage your own rides.");
    }
}
