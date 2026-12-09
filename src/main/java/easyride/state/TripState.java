package easyride.state;

import easyride.domain.RuleViolation;
import easyride.domain.TripAction;
import easyride.domain.TripStatus;
import java.util.Map;
import java.util.Optional;
public interface TripState {
    Map<TripAction, TripStatus> transitions();
    default TripStatus apply(TripAction action) {
        return Optional.ofNullable(transitions().get(action))
                .orElseThrow(() -> new RuleViolation("This trip cannot perform " + action + ". Refresh its status."));
    }
}
