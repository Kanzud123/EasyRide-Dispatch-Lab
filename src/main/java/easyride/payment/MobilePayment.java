package easyride.payment;

import easyride.domain.Checks;

/** Shared rule for mobile wallets: a Bangladeshi mobile number is required. */
abstract class MobilePayment extends AbstractPayment {
    @Override protected void validate(String number) {
        Checks.require(number.matches("01[3-9][0-9]{8}"), "Enter a valid 11-digit " + name() + " number, for example 017XXXXXXXX.");
    }
}
