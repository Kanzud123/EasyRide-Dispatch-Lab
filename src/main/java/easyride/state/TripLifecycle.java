package easyride.state;

import easyride.domain.TripAction;
import easyride.domain.TripStatus;
import java.util.Map;
import java.util.Set;
public final class TripLifecycle {
    private final Map<TripStatus, TripState> states = Map.of(
            TripStatus.REQUESTED, new RequestedState(), TripStatus.EN_ROUTE, new EnRouteState(),
            TripStatus.COMPLETED, new TerminalState(), TripStatus.CANCELLED, new TerminalState());
    public TripStatus apply(TripStatus current, TripAction action) { return states.get(current).apply(action); }
    public Set<TripAction> allowed(TripStatus current) { return states.get(current).transitions().keySet(); }
}
