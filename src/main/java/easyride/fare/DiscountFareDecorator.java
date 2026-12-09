package easyride.fare;

import java.math.BigDecimal;
public final class DiscountFareDecorator implements FareCalculator {
    private final FareCalculator wrapped;
    public DiscountFareDecorator(FareCalculator wrapped) { this.wrapped = wrapped; }
    public FareQuote quote(BigDecimal km) {
        FareQuote base = wrapped.quote(km);
        return base.append(new FareLine("Promo (up to BDT 20)", -Math.min(2000, base.total().poisha())));
    }
}
