package easyride.state;

import easyride.domain.TripAction;
import easyride.domain.TripStatus;
import java.util.Map;
public final class EnRouteState implements TripState {
    public Map<TripAction, TripStatus> transitions() { return Map.of(TripAction.COMPLETE, TripStatus.COMPLETED); }
}
