package easyride;


import easyride.application.*;
import easyride.auth.*;
import easyride.domain.*;
import easyride.export.ReportExporter;
import easyride.storage.SqliteDatabase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.sql.DriverManager;
import java.util.List;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class SessionAndMigrationTest {
    @TempDir Path dir;
    private AuthenticatedDispatch protectedService(SessionManager sessions, SessionHandle handle) {
        return new AuthenticatedDispatch(TestSupport.service(dir.resolve("app.db")), new ReportExporter(dir.resolve("exports")), sessions, handle);
    }
    @Test void unauthenticatedReadsAndWritesAreRejected() {
        var sessions = new SessionManager(); var fake = new SessionHandle("forged", TestSupport.rider("C01")); var app = protectedService(sessions, fake);
        assertThrows(RuleViolation.class, app::snapshot);
        assertThrows(RuleViolation.class, () -> app.book(TestSupport.request("C01")));
        assertThrows(RuleViolation.class, app::exportTrips); assertFalse(Files.exists(dir.resolve("exports")));
        assertTrue(TestSupport.service(dir.resolve("app.db")).snapshot().trips().isEmpty());
    }
    @Test void logoutRevokesAllAppOperationsIncludingExports() {
        TestSupport.enableFleet(dir.resolve("app.db"));
        var sessions = new SessionManager(); var handle = sessions.open(TestSupport.rider("C01")); var app = protectedService(sessions, handle);
        Trip trip = app.book(TestSupport.request("C01")); sessions.logout(handle);
        assertFalse(sessions.isActive(handle));
        List<org.junit.jupiter.api.function.Executable> calls = List.of(app::snapshot, app::strategies,
                () -> app.preview(TestSupport.request("C01")), () -> app.book(TestSupport.request("C01")),
                () -> app.accept(trip.id()), () -> app.complete(trip.id(), "Cash", ""), () -> app.cancel(trip.id()),
                () -> app.registerDriver("Other", 4.5, TestSupport.PICKUP.point()), app::exportTrips, () -> app.receipt(trip.id()));
        calls.forEach(call -> assertThrows(RuleViolation.class, call));
        var original = TestSupport.service(dir.resolve("app.db"));
        assertEquals(TripStatus.REQUESTED, original.snapshot().trips().get(0).status());
        assertTrue(original.snapshot().payments().isEmpty());
    }
    @Test void laterLoginDoesNotReviveOldSessionOrAllowOldLogout() {
        var sessions = new SessionManager(); var first = sessions.open(TestSupport.DISPATCHER); var oldApp = protectedService(sessions, first);
        sessions.logout(first); var second = sessions.open(TestSupport.DISPATCHER);
        assertNotEquals(first.token(), second.token());
        assertThrows(RuleViolation.class, oldApp::snapshot); assertThrows(RuleViolation.class, () -> sessions.logout(first));
        assertEquals(3, protectedService(sessions, second).snapshot().customers().size());
    }
    @Test void activeOperationFinishesBeforeLogoutReturns() throws Exception {
        var sessions = new SessionManager(); var handle = sessions.open(TestSupport.DISPATCHER);
        var entered = new CountDownLatch(1); var release = new CountDownLatch(1); var pool = Executors.newFixedThreadPool(2);
        try {
            var work = pool.submit(() -> sessions.use(handle, () -> {
                entered.countDown();
                try { assertTrue(release.await(10, TimeUnit.SECONDS)); } catch (InterruptedException ex) { throw new RuntimeException(ex); }
                return "finished";
            }));
            assertTrue(entered.await(5, TimeUnit.SECONDS)); var logout = pool.submit(() -> sessions.logout(handle));
            release.countDown(); assertEquals("finished", work.get(10, TimeUnit.SECONDS)); logout.get(10, TimeUnit.SECONDS);
            assertThrows(RuleViolation.class, () -> sessions.use(handle, () -> "blocked"));
        } finally { release.countDown(); pool.shutdownNow(); }
    }
    @Test void versionOneDatabaseUpgradesWithoutLosingTripOrWallet() throws Exception {
        Path file = dir.resolve("legacy.db"); TestSupport.enableFleet(file); var old = TestSupport.service(file);
        var trip = old.book(TestSupport.request("C01")); old.accept(trip.id(), trip.driverId()); old.complete(trip.id(), "Cash", "");
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + file); var statement = connection.createStatement()) {
            statement.execute("DROP TABLE operators"); statement.execute("DROP TABLE accounts"); statement.execute("PRAGMA user_version=1");
        }
        var upgraded = new SqliteDatabase(file); var newService = TestSupport.service(file);
        assertEquals(1, newService.snapshot().payments().size());
        assertEquals(TripStatus.COMPLETED, newService.snapshot().trips().get(0).status());
        boolean needsSetup = upgraded.execute(s -> s.firstOperator().isEmpty());
        assertTrue(needsSetup);
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + file); var statement = connection.createStatement(); var result = statement.executeQuery("PRAGMA user_version")) {
            assertTrue(result.next()); assertEquals(4, result.getInt(1));
        }
    }
    @Test void versionThreeKeepsLoginsAndLetsTheOriginalDriverAcceptAPendingTrip() throws Exception {
        Path file = dir.resolve("v3.db"); var database = new SqliteDatabase(file);
        var auth = new AuthService(database, new Pbkdf2PasswordHasher(), TestSupport.CLOCK);
        char[] password = "Legacy account passphrase".toCharArray();
        auth.register(Role.RIDER, "legacy-rider", "Rider", password, password);
        auth.register(Role.DISPATCHER, "legacy-office", "Office", password, password);
        var rider = auth.login("legacy-rider", password);
        TestSupport.enableFleet(file);
        Trip pending = TestSupport.service(file).book(TestSupport.request(rider.customerId()));
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + file); var statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE old_accounts(username TEXT PRIMARY KEY COLLATE NOCASE, display_name TEXT NOT NULL,
                      salt TEXT NOT NULL, password_hash TEXT NOT NULL, iterations INTEGER NOT NULL, created_at TEXT NOT NULL,
                      role TEXT NOT NULL CHECK(role IN ('RIDER','DISPATCHER')), customer_id TEXT NOT NULL)
                    """);
            statement.execute("""
                    INSERT INTO old_accounts SELECT username,display_name,salt,password_hash,iterations,created_at,role,customer_id
                      FROM accounts WHERE role <> 'DRIVER'
                    """);
            statement.execute("DROP TABLE accounts"); statement.execute("ALTER TABLE old_accounts RENAME TO accounts");
            statement.execute("PRAGMA user_version=3");
        }
        var upgraded = new AuthService(new SqliteDatabase(file), new Pbkdf2PasswordHasher(), TestSupport.CLOCK);
        assertEquals(rider, upgraded.login("legacy-rider", password, Role.RIDER));
        var sessions = new SessionManager(); var admin = sessions.open(upgraded.login("legacy-office", password, Role.DISPATCHER));
        upgraded.createFleetDriverLogin(sessions, admin, pending.driverId(), "original-driver", password);
        var driver = sessions.open(upgraded.login("original-driver", password, Role.DRIVER));
        var app = new AuthenticatedDispatch(TestSupport.service(file), new ReportExporter(dir.resolve("exports")), sessions, driver);
        assertEquals(List.of(pending), app.snapshot().trips());
        assertEquals(TripStatus.EN_ROUTE, app.accept(pending.id()).status());
    }
    @Test void oldDispatcherAccountSurvivesTheUpgrade() throws Exception {
        Path file = dir.resolve("v2.db"); new SqliteDatabase(file);
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + file); var statement = connection.createStatement()) {
            statement.execute("INSERT INTO operators VALUES (1,'boss','Boss','s','h',600000,'2026-01-01T00:00:00Z')");
        }
        var account = new SqliteDatabase(file).execute(s -> s.operator("boss").orElseThrow());
        assertEquals(Role.DISPATCHER, account.role());
    }
    @Test void rolesLimitWhatEachAccountCanDo() {
        TestSupport.enableFleet(dir.resolve("app.db"));
        var sessions = new SessionManager();
        var first = protectedService(sessions, sessions.open(TestSupport.rider("C01")));
        Trip trip = first.book(TestSupport.request("C01"));
        assertThrows(RuleViolation.class, () -> first.accept(trip.id()));
        assertThrows(RuleViolation.class, () -> first.registerDriver("Other", 4.5, TestSupport.PICKUP.point()));
        var second = protectedService(sessions, sessions.open(TestSupport.rider("C02")));
        assertTrue(second.snapshot().trips().isEmpty());
        assertThrows(RuleViolation.class, () -> second.cancel(trip.id()));
        assertThrows(RuleViolation.class, () -> second.book(TestSupport.request("C01")));
        var dispatcher = protectedService(sessions, sessions.open(TestSupport.DISPATCHER));
        assertEquals(1, dispatcher.snapshot().trips().size());
        assertThrows(RuleViolation.class, () -> dispatcher.accept(trip.id()));
    }
    @Test void newerSchemaIsRejected() throws Exception {
        Path file = dir.resolve("future.db"); new SqliteDatabase(file);
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + file); var statement = connection.createStatement()) { statement.execute("PRAGMA user_version=99"); }
        assertThrows(RuleViolation.class, () -> new SqliteDatabase(file));
    }
}
