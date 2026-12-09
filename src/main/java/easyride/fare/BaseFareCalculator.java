package easyride.fare;

import easyride.domain.Checks;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
public final class BaseFareCalculator implements FareCalculator {
    public FareQuote quote(BigDecimal distanceKm) {
        Checks.require(distanceKm.compareTo(new BigDecimal("0.1")) >= 0
                && distanceKm.compareTo(new BigDecimal("100")) <= 0, "Distance must be 0.1 to 100 km.");
        long amount = distanceKm.multiply(new BigDecimal("3000")).setScale(0, RoundingMode.HALF_UP).longValueExact();
        return new FareQuote(List.of(new FareLine(distanceKm.toPlainString() + " km x BDT 30", amount)));
    }
}
