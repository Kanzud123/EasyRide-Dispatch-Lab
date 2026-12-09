package easyride.payment;

import easyride.domain.Payment;
import easyride.domain.Trip;
import java.time.Instant;

/** Strategy pattern: every way of paying is interchangeable behind this interface. */
public interface PaymentMethod {
    String name();
    Payment pay(Trip trip, String mobileNumber, Instant at);
}
