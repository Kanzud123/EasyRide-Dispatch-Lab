package easyride.payment;

import easyride.domain.Money;

public final class CashPayment extends AbstractPayment {
    @Override public String name() { return "Cash"; }
    @Override protected void validate(String number) {}
    @Override protected String transfer(String number, Money amount) { return "CASH-RECEIVED"; }
}
