package easyride.fare;

import java.math.BigDecimal;
public final class SurgeFareDecorator implements FareCalculator {
    private final FareCalculator wrapped;
    public SurgeFareDecorator(FareCalculator wrapped) { this.wrapped = wrapped; }
    public FareQuote quote(BigDecimal km) {
        return wrapped.quote(km).append(new FareLine("Rain surcharge (demo policy)", 5000));
    }
}
