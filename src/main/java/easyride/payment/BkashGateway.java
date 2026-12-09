package easyride.payment;

import java.util.UUID;

/** Stand-in for the bKash merchant API (its own method names, amount in taka text). No money moves. */
final class BkashGateway {
    String sendPayment(String walletNumber, String takaAmount) {
        return "BKH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
