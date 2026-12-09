package easyride;

import easyride.application.*;
import easyride.auth.*;
import easyride.domain.*;
import easyride.export.ReportExporter;
import easyride.storage.SqliteDatabase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class DriverAcceptanceTest {
    @TempDir Path dir;
    private static final String PASSWORD = "Local driver test passphrase";
    private char[] password() { return PASSWORD.toCharArray(); }
    private Path file() { return dir.resolve("requests.db"); }
    private AuthService accounts() {
        return new AuthService(new SqliteDatabase(file()), new Pbkdf2PasswordHasher(), TestSupport.CLOCK);
    }
    private AuthenticatedDispatch workspace(RideService core, Operator operator) {
        var sessions = new SessionManager();
        return new AuthenticatedDispatch(core, new ReportExporter(dir.resolve("exports")), sessions, sessions.open(operator));
    }
    @Test void onlyTheMatchedDriverCanSeeAndAcceptTheRequest() {
        var auth = accounts(); var core = TestSupport.service(file());
        assertTrue(core.preview(TestSupport.request("C01")).candidates().isEmpty());
        assertThrows(RuleViolation.class, () -> core.book(TestSupport.request("C01")));
        auth.register(Role.DRIVER, "nearby", "Arif", password(), password(), Optional.of(TestSupport.PICKUP.point()));
        auth.register(Role.DRIVER, "distant", "Arif", password(), password(), Optional.of(TestSupport.DESTINATION.point()));
        var assigned = auth.login("nearby", password(), Role.DRIVER);
        assertEquals(assigned, accounts().login("nearby", password(), Role.DRIVER));
        assertThrows(RuleViolation.class, () -> auth.login("nearby", password(), Role.RIDER));
        var driver = workspace(core, assigned);
        var otherDriver = workspace(core, auth.login("distant", password(), Role.DRIVER));
        var rider = workspace(core, TestSupport.rider("C01"));
        List<TripStatus> seen = new ArrayList<>(), otherSeen = new ArrayList<>();
        driver.subscribe(t -> seen.add(t.status()));
        otherDriver.subscribe(t -> otherSeen.add(t.status()));

        Trip request = rider.book(TestSupport.request("C01"));
        assertEquals(assigned.driverId(), request.driverId());
        assertEquals(List.of(request), driver.snapshot().trips());
        assertTrue(otherDriver.snapshot().trips().isEmpty());
        assertThrows(RuleViolation.class, () -> otherDriver.receipt(request.id()));
        assertThrows(RuleViolation.class, () -> otherDriver.accept(request.id()));
        assertThrows(RuleViolation.class, () -> rider.accept(request.id()));
        assertThrows(RuleViolation.class, () -> rider.complete(request.id(), "Cash", ""));
        assertThrows(RuleViolation.class, () -> driver.cancel(request.id()));
        assertThrows(RuleViolation.class, () -> driver.book(TestSupport.request("C01")));

        assertEquals(TripStatus.EN_ROUTE, driver.accept(request.id()).status());
        assertThrows(RuleViolation.class, () -> driver.accept(request.id()));
        assertThrows(RuleViolation.class, () -> driver.complete(request.id(), "Cash", ""));
        assertEquals(TripStatus.EN_ROUTE, rider.snapshot().trips().get(0).status());
        rider.complete(request.id(), "Cash", "");
        assertEquals(List.of("BOOK", "ACCEPT", "COMPLETE"), driver.snapshot().events().stream().map(TripEvent::action).toList());
        assertEquals(List.of(TripStatus.REQUESTED, TripStatus.EN_ROUTE, TripStatus.COMPLETED), seen);
        assertTrue(otherSeen.isEmpty());
        assertTrue(otherDriver.snapshot().payments().isEmpty());
        assertTrue(otherDriver.snapshot().events().isEmpty());
    }
    @Test void existingDriverCanReceiveOneLoginFromAnActiveDispatcherSession() {
        var auth = accounts(); var sessions = new SessionManager();
        var rider = sessions.open(TestSupport.rider("C01"));
        assertThrows(RuleViolation.class, () -> auth.createFleetDriverLogin(sessions, rider, "D01", "fleet-driver", password()));
        var dispatcher = sessions.open(TestSupport.DISPATCHER);
        auth.createFleetDriverLogin(sessions, dispatcher, "D01", "fleet-driver", password());
        assertThrows(RuleViolation.class, () -> auth.createFleetDriverLogin(sessions, dispatcher, "D01", "different-login", password()));
        assertThrows(RuleViolation.class, () -> auth.createFleetDriverLogin(sessions, dispatcher, "D02", "FLEET-DRIVER", password()));
        sessions.logout(dispatcher);
        assertThrows(RuleViolation.class, () -> auth.createFleetDriverLogin(sessions, dispatcher, "D02", "second-driver", password()));

        assertEquals("D01", auth.login("fleet-driver", password(), Role.DRIVER).driverId());
        var core = TestSupport.service(file());
        assertEquals(4, core.snapshot().drivers().size());
        assertEquals(List.of("D01"), core.preview(TestSupport.request("C01")).candidates().stream().map(c -> c.driver().id()).toList());
    }
    @Test void concurrentAcceptanceAndCancellationCommitOnlyOneDecision() throws Exception {
        TestSupport.enableFleet(file());
        var core = TestSupport.service(file()); var rider = workspace(core, TestSupport.rider("C01"));
        Trip trip = rider.book(TestSupport.request("C01"));
        Operator operator = accounts().login("login-" + trip.driverId(), "Test fleet passphrase".toCharArray(), Role.DRIVER);
        var driver = workspace(TestSupport.service(file()), operator);
        var pool = Executors.newFixedThreadPool(2); var start = new CountDownLatch(1);
        try {
            var accept = pool.submit(() -> attempt(start, () -> driver.accept(trip.id())));
            var cancel = pool.submit(() -> attempt(start, () -> rider.cancel(trip.id())));
            start.countDown();
            assertNotEquals(accept.get(10, TimeUnit.SECONDS), cancel.get(10, TimeUnit.SECONDS));
            assertEquals(2, core.snapshot().events().size());
            assertTrue(List.of("ACCEPT", "CANCEL").contains(core.snapshot().events().get(1).action()));
            assertTrue(core.snapshot().payments().isEmpty());
        } finally { pool.shutdownNow(); }
    }
    private boolean attempt(CountDownLatch start, Runnable action) throws InterruptedException {
        start.await();
        try { action.run(); return true; }
        catch (RuleViolation ex) { return false; }
    }
}
