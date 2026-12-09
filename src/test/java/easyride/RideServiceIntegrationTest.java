package easyride;


import easyride.application.*;
import easyride.domain.*;
import easyride.fare.*;
import easyride.matching.*;
import easyride.port.*;
import easyride.state.*;
import easyride.storage.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class RideServiceIntegrationTest {
    @TempDir Path dir;
    private Path db() { return dir.resolve("rides.db"); }
    @BeforeEach void setUpDriverLogins() { TestSupport.enableFleet(db()); }
    @Test void bookingReservesDriverButDoesNotChargeAndCompletionChargesExactlyOnce() {
        var service = TestSupport.service(db());
        var trip = service.book(TestSupport.request("C01"));
        assertEquals("D01", trip.driverId());
        assertTrue(service.snapshot().payments().isEmpty());
        assertFalse(service.snapshot().drivers().stream().filter(d -> d.id().equals(trip.driverId())).findFirst().orElseThrow().available());
        assertEquals(TripStatus.EN_ROUTE, service.accept(trip.id(), trip.driverId()).status());
        assertEquals(TripStatus.COMPLETED, service.complete(trip.id(), "Cash", "").status());
        assertThrows(RuleViolation.class, () -> service.complete(trip.id(), "Cash", ""));
        assertEquals(1, service.snapshot().payments().size());
        assertEquals(3, service.snapshot().events().size());
        assertEquals(4, service.snapshot().drivers().stream().filter(Driver::available).count());
        assertEquals(trip.fare(), service.snapshot().revenue());
    }
    @Test void requestedCancellationReleasesDriverWithoutPayment() {
        var service = TestSupport.service(db()); var trip = service.book(TestSupport.request("C01"));
        assertEquals(TripStatus.CANCELLED, service.cancel(trip.id()).status());
        assertTrue(service.snapshot().payments().isEmpty());
        assertEquals(4, service.snapshot().drivers().stream().filter(Driver::available).count());
        assertThrows(RuleViolation.class, () -> service.accept(trip.id(), trip.driverId()));
    }
    @Test void directCompletionAndCancellationAfterPickupAreRejected() {
        var service = TestSupport.service(db()); var trip = service.book(TestSupport.request("C01"));
        assertThrows(RuleViolation.class, () -> service.complete(trip.id(), "Cash", ""));
        service.accept(trip.id(), trip.driverId());
        assertThrows(RuleViolation.class, () -> service.cancel(trip.id()));
        assertTrue(service.snapshot().payments().isEmpty());
    }
    @Test void activeCustomerCannotDoubleBook() {
        var service = TestSupport.service(db()); service.book(TestSupport.request("C01"));
        assertThrows(RuleViolation.class, () -> service.book(TestSupport.request("C01")));
        assertEquals(1, service.snapshot().trips().size());
    }
    @Test void bkashAndUpayNeedAValidNumberAndSaveAReference() {
        var service = TestSupport.service(db()); var a = service.book(TestSupport.request("C01")); service.accept(a.id(), a.driverId());
        assertThrows(RuleViolation.class, () -> service.complete(a.id(), "bKash", "123"));
        assertThrows(RuleViolation.class, () -> service.complete(a.id(), "Card", "01712345678"));
        assertTrue(service.snapshot().payments().isEmpty());
        service.complete(a.id(), "bKash", "01712345678");
        var b = service.book(TestSupport.request("C02")); service.accept(b.id(), b.driverId()); service.complete(b.id(), "Upay", "01812345678");
        var references = service.snapshot().payments().stream().map(p -> p.reference().substring(0, 4)).sorted().toList();
        assertEquals(List.of("BKH-", "UPY-"), references);
    }
    @Test void observersHearEveryTripChangeUntilRemoved() {
        var service = TestSupport.service(db()); List<TripStatus> seen = new ArrayList<>();
        Runnable stop = service.subscribe(trip -> seen.add(trip.status()));
        var trip = service.book(TestSupport.request("C01")); service.accept(trip.id(), trip.driverId()); stop.run(); service.complete(trip.id(), "Cash", "");
        assertEquals(List.of(TripStatus.REQUESTED, TripStatus.EN_ROUTE), seen);
    }
    private String addRider(String name) {
        return new SqliteDatabase(db()).execute(s -> { s.addCustomer(new Customer("R-" + name, name)); return "R-" + name; });
    }
    @Test void matchingSkipsReservedDriver() {
        var service = TestSupport.service(db());
        var a = service.book(TestSupport.request("C01")); var b = service.book(TestSupport.request("C02"));
        assertNotEquals(a.driverId(), b.driverId());
    }
    @Test void exhaustedFleetFailsCleanly() {
        var service = TestSupport.service(db());
        for (int i = 0; i < 4; i++) {
            service.book(TestSupport.request(addRider("Rider" + i)));
        }
        assertThrows(RuleViolation.class, () -> service.book(TestSupport.request("C01")));
        assertEquals(4, service.snapshot().trips().size());
    }
    @Test void restartPreservesTripAndPayment() {
        var service = TestSupport.service(db()); var t = service.book(TestSupport.request("C01")); service.accept(t.id(), t.driverId()); service.complete(t.id(), "Cash", "");
        var restored = TestSupport.service(db());
        assertEquals(1, restored.snapshot().trips().size());
        assertEquals(TripStatus.COMPLETED, restored.snapshot().trips().get(0).status());
        assertEquals(1, restored.snapshot().payments().size());
        assertEquals(3, restored.snapshot().events().size());
    }
    @Test void activeTripReservationSurvivesRestart() {
        var first = TestSupport.service(db()); var trip = first.book(TestSupport.request("C01"));
        var restored = TestSupport.service(db());
        assertThrows(RuleViolation.class, () -> restored.book(TestSupport.request("C01")));
        assertFalse(restored.snapshot().drivers().stream().filter(d -> d.id().equals(trip.driverId())).findFirst().orElseThrow().available());
    }
    @Test void transactionRollbackRemovesEarlierWritesWhenLaterOneFails() {
        var database = new SqliteDatabase(db());
        assertThrows(IllegalStateException.class, () -> database.execute(s -> {
            s.addCustomer(new Customer("TEMP", "Temporary"));
            throw new IllegalStateException("Simulated failure after writes");
        }));
        var service = TestSupport.service(db());
        assertTrue(service.snapshot().payments().isEmpty());
        assertEquals(3, service.snapshot().customers().size());
    }
    @Test void duplicatePaymentFailureRollsBackTripState() {
        var database = new SqliteDatabase(db());
        var first = TestSupport.service(db()); var trip = first.book(TestSupport.request("C01")); first.accept(trip.id(), trip.driverId());
        database.execute(s -> { s.addPayment(new Payment(trip.id(), "C01", "Cash", "OLD", trip.fare(), TestSupport.CLOCK.instant())); return 0; });
        assertThrows(StorageFailure.class, () -> first.complete(trip.id(), "Cash", ""));
        assertEquals(TripStatus.EN_ROUTE, first.snapshot().trips().get(0).status());
        assertEquals(2, first.snapshot().events().size());
    }
    @Test void concurrentBookingsForSameCustomerProduceOnlyOneActiveTrip() throws Exception {
        var one = TestSupport.service(db()); var two = TestSupport.service(db());
        var start = new CountDownLatch(1); var pool = Executors.newFixedThreadPool(2);
        try {
            Callable<Boolean> a = () -> bookAfterLatch(one, start); Callable<Boolean> b = () -> bookAfterLatch(two, start);
            var first = pool.submit(a); var second = pool.submit(b); start.countDown();
            long successes = List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)).stream().filter(Boolean::booleanValue).count();
            assertEquals(1, successes); assertEquals(1, one.snapshot().trips().size());
        } finally { pool.shutdownNow(); }
    }
    private boolean bookAfterLatch(RideService service, CountDownLatch start) throws Exception {
        start.await();
        try { service.book(TestSupport.request("C01")); return true; }
        catch (RuleViolation ex) { return false; }
    }
    @Test void simultaneousCompletionDoesNotDoubleCharge() throws Exception {
        var one = TestSupport.service(db()); var two = TestSupport.service(db());
        var t = one.book(TestSupport.request("C01")); one.accept(t.id(), t.driverId());
        var pool = Executors.newFixedThreadPool(2); var start = new CountDownLatch(1);
        try {
            var first = pool.submit(() -> completeAfterLatch(one, t.id(), start));
            var second = pool.submit(() -> completeAfterLatch(two, t.id(), start)); start.countDown();
            assertEquals(1, List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)).stream().filter(Boolean::booleanValue).count());
            assertEquals(1, one.snapshot().payments().size());
        } finally { pool.shutdownNow(); }
    }
    private boolean completeAfterLatch(RideService service, String id, CountDownLatch start) throws Exception {
        start.await();
        try { service.complete(id, "Cash", ""); return true; } catch (RuleViolation ex) { return false; }
    }
    @Test void canRegisterDriverAndPersistIt() {
        var service = TestSupport.service(db()); var driver = service.registerDriver("Campus driver", 4.3, TestSupport.PICKUP.point());
        assertTrue(driver.available()); assertEquals(5, TestSupport.service(db()).snapshot().drivers().size());
    }
    @Test void sqlMetacharactersAreStoredAsData() {
        var service = TestSupport.service(db()); String name = "O'Brien'); DROP TABLE trips;--";
        String id = addRider(name);
        assertEquals(name, TestSupport.customer(service, id).name());
        assertTrue(service.snapshot().trips().isEmpty());
    }
    @Test void unknownPolicyAndCustomerDoNotCreateTrips() {
        var service = TestSupport.service(db()); var base = TestSupport.request("C01");
        assertThrows(RuleViolation.class, () -> service.book(new BookingRequest("C01", base.pickup(), base.destination(), "Unknown", Set.of())));
        assertThrows(RuleViolation.class, () -> service.book(TestSupport.request("missing")));
        assertThrows(RuleViolation.class, () -> service.accept("missing", "D01"));
        assertTrue(service.snapshot().trips().isEmpty());
    }
}
