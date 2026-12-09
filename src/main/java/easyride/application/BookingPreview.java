package easyride.application;

import easyride.fare.FareQuote;
import easyride.matching.DriverCandidate;
import java.util.List;
public record BookingPreview(FareQuote fare, List<DriverCandidate> candidates, String explanation) {
    public BookingPreview { candidates = List.copyOf(candidates); }
}
