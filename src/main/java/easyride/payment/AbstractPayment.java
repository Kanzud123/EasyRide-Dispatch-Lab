package easyride.payment;

import easyride.domain.Money;
import easyride.domain.Payment;
import easyride.domain.Trip;
import java.time.Instant;

/** Template Method pattern: the payment steps are fixed; subclasses fill in validate() and transfer(). */
abstract class AbstractPayment implements PaymentMethod {
    @Override public final Payment pay(Trip trip, String mobileNumber, Instant at) {
        String number = mobileNumber.strip();
        validate(number);
        String reference = transfer(number, trip.fare());
        return new Payment(trip.id(), trip.customerId(), name(), reference, trip.fare(), at);
    }
    protected abstract void validate(String number);
    protected abstract String transfer(String number, Money amount);
}
