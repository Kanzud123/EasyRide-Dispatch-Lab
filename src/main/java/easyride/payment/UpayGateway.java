package easyride.payment;

import java.util.UUID;

/** Stand-in for the Upay merchant API (its own argument order, amount in poisha). No money moves. */
final class UpayGateway {
    String charge(long poisha, String msisdn) {
        return "UPY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
