package easyride;


import easyride.application.*;
import easyride.auth.*;
import easyride.domain.*;
import easyride.fare.*;
import easyride.matching.*;
import easyride.payment.*;
import easyride.state.*;
import easyride.storage.*;
import java.nio.file.Path;
import java.time.*;
import java.util.*;

final class TestSupport {
    static final Stop PICKUP = new Stop("TSC", new GeoPoint(23.7328, 90.3959));
    static final Stop DESTINATION = new Stop("Dhanmondi", new GeoPoint(23.7516, 90.374));
    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-05T09:00:00Z"), ZoneOffset.UTC);
    private static final PasswordDigest DRIVER_DIGEST = new Pbkdf2PasswordHasher().hash("Test fleet passphrase".toCharArray());
    static void enableFleet(Path file) {
        new SqliteDatabase(file).execute(store -> {
            for (var driver : store.drivers()) {
                store.addOperator(new StoredOperator("login-" + driver.id(), driver.name(), DRIVER_DIGEST,
                        CLOCK.instant(), Role.DRIVER, "", driver.id()));
            }
            return null;
        });
    }
    static RideService service(Path database) {
        return new RideService(new SqliteDatabase(database), new FarePolicy(), new TripLifecycle(),
                List.of(new NearestDriverStrategy(), new HighestRatedDriverStrategy()),
                List.of(new CashPayment(), new BkashPayment(), new UpayPayment()), CLOCK,
                () -> UUID.randomUUID().toString());
    }
    static BookingRequest request(String customer) {
        return new BookingRequest(customer, PICKUP, DESTINATION, "Nearest pickup",
                Set.of(FareOption.RAIN, FareOption.PROMO));
    }
    static Customer customer(RideService service, String id) {
        return service.snapshot().customers().stream().filter(c -> c.id().equals(id)).findFirst().orElseThrow();
    }
    static Operator rider(String customerId) { return new Operator("rider", "Rider", Role.RIDER, customerId); }
    static final Operator DISPATCHER = new Operator("dispatcher", "Operator", Role.DISPATCHER, "");
    private TestSupport() {}
}
