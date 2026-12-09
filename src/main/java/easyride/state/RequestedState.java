package easyride.state;

import easyride.domain.TripAction;
import easyride.domain.TripStatus;
import java.util.Map;
public final class RequestedState implements TripState {
    public Map<TripAction, TripStatus> transitions() { return Map.of(TripAction.ACCEPT, TripStatus.EN_ROUTE, TripAction.CANCEL, TripStatus.CANCELLED); }
}
