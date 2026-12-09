package easyride.payment;

import easyride.domain.Money;

/** Adapter pattern: converts the Upay API to our PaymentMethod interface. */
public final class UpayPayment extends MobilePayment {
    private final UpayGateway gateway = new UpayGateway();
    @Override public String name() { return "Upay"; }
    @Override protected String transfer(String number, Money amount) { return gateway.charge(amount.poisha(), number); }
}
