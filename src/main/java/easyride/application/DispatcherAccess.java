package easyride.application;

import easyride.auth.Operator;
import easyride.domain.Trip;

final class DispatcherAccess implements AccessPolicy {
    public boolean canSee(Operator operator, Trip trip) { return true; }
    public DashboardSnapshot visible(DashboardSnapshot all, Operator operator) { return all; }
    public void requireFleetManagement() {}
}
