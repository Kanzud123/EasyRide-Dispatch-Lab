package easyride.fare;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Set;
public final class FarePolicy {
    public FareQuote quote(BigDecimal km, Set<FareOption> options) {
        FareCalculator calculator = new BaseFareCalculator();
        for (FareOption option : Arrays.stream(FareOption.values()).filter(options::contains).toList()) {
            calculator = option.apply(calculator);
        }
        return calculator.quote(km);
    }
}
