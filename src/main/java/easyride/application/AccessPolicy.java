package easyride.application;

import easyride.auth.Operator;
import easyride.domain.RuleViolation;
import easyride.domain.Trip;

/** Strategy pattern: what each role may see and do. */
interface AccessPolicy {
    boolean canSee(Operator operator, Trip trip);
    DashboardSnapshot visible(DashboardSnapshot all, Operator operator);
    default void requireRide(Operator operator, String customerId) {
        throw new RuleViolation("Only the rider can request, pay for or cancel their ride.");
    }
    default void requireFleetManagement() { throw new RuleViolation("Only a dispatcher can manage the fleet."); }
}
