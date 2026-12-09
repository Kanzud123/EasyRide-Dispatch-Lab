package easyride.payment;

import easyride.domain.Money;

/** Adapter pattern: converts the bKash API to our PaymentMethod interface. */
public final class BkashPayment extends MobilePayment {
    private final BkashGateway gateway = new BkashGateway();
    @Override public String name() { return "bKash"; }
    @Override protected String transfer(String number, Money amount) { return gateway.sendPayment(number, amount.amount()); }
}
