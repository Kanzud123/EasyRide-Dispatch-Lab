package easyride.fare;

import java.util.function.UnaryOperator;
/** Enum order fixes surcharge-before-discount composition. */
public enum FareOption {
    RAIN(SurgeFareDecorator::new), PROMO(DiscountFareDecorator::new);
    private final UnaryOperator<FareCalculator> decorator;
    FareOption(UnaryOperator<FareCalculator> decorator) { this.decorator = decorator; }
    public FareCalculator apply(FareCalculator base) { return decorator.apply(base); }
}
