package easyride;


import easyride.domain.*;
import easyride.state.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class LifecycleTest {
    private final TripLifecycle lifecycle = new TripLifecycle();
    @ParameterizedTest @CsvSource({"REQUESTED,ACCEPT,EN_ROUTE", "REQUESTED,CANCEL,CANCELLED", "EN_ROUTE,COMPLETE,COMPLETED"})
    void legalTransitions(TripStatus state, TripAction action, TripStatus expected) {
        assertEquals(expected, lifecycle.apply(state, action));
    }
    @ParameterizedTest @CsvSource({"REQUESTED,COMPLETE", "EN_ROUTE,ACCEPT", "EN_ROUTE,CANCEL", "COMPLETED,ACCEPT",
            "COMPLETED,COMPLETE", "COMPLETED,CANCEL", "CANCELLED,ACCEPT", "CANCELLED,COMPLETE", "CANCELLED,CANCEL"})
    void illegalTransitionsAreRejected(TripStatus state, TripAction action) {
        assertThrows(RuleViolation.class, () -> lifecycle.apply(state, action));
    }
    @Test void transitionTableIsImmutable() {
        assertThrows(UnsupportedOperationException.class, () -> new RequestedState().transitions().clear());
    }
}
