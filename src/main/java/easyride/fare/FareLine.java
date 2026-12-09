package easyride.fare;

import java.math.BigDecimal;
public record FareLine(String label, long poisha) {
    @Override public String toString() {
        return label + ": BDT " + BigDecimal.valueOf(poisha, 2).toPlainString();
    }
}
