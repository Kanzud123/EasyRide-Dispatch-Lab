package easyride.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Non-negative money stored as integer poisha; no floating-point wallet arithmetic. */
public record Money(long poisha) {
    public Money { Checks.require(poisha >= 0, "Money cannot be negative."); }
    public static Money bdt(String amount) {
        try {
            BigDecimal value = new BigDecimal(amount.strip());
            Checks.require(value.signum() >= 0, "Amount cannot be negative.");
            return new Money(value.movePointRight(2).setScale(0, RoundingMode.UNNECESSARY).longValueExact());
        } catch (NumberFormatException | ArithmeticException ex) {
            throw new RuleViolation("Enter a valid BDT amount with at most two decimal places.");
        }
    }
    public String amount() { return BigDecimal.valueOf(poisha, 2).toPlainString(); }
    @Override public String toString() { return "BDT " + amount(); }
}
