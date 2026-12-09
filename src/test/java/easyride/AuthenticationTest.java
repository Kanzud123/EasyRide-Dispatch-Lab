package easyride;


import easyride.auth.*;
import easyride.domain.RuleViolation;
import easyride.storage.SqliteDatabase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Path;
import java.time.*;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class AuthenticationTest {
    @TempDir Path dir;
    private static final String PASSWORD = "Example passphrase 2026!";
    private AuthService service() { return new AuthService(new SqliteDatabase(dir.resolve("auth.db")), new Pbkdf2PasswordHasher(), TestSupport.CLOCK); }
    private void setup(AuthService service) { service.register(Role.DISPATCHER, "dispatcher", "Test operator", PASSWORD.toCharArray(), PASSWORD.toCharArray()); }
    @Test void firstRunSetupThenLoginAndRestartWork() {
        var auth = service(); assertEquals(AuthMode.SETUP, auth.mode()); setup(auth);
        assertEquals(AuthMode.LOGIN, auth.mode());
        assertEquals(new Operator("dispatcher", "Test operator", Role.DISPATCHER, ""), auth.login(" DISPATCHER ", PASSWORD.toCharArray()));
        assertEquals(AuthMode.LOGIN, service().mode());
        assertEquals("dispatcher", service().login("dispatcher", PASSWORD.toCharArray()).username());
    }
    @Test void takenUsernameCannotReplaceCredentials() {
        var auth = service(); setup(auth);
        assertThrows(RuleViolation.class, () -> auth.register(Role.RIDER, "dispatcher", "Other", "Another long password".toCharArray(), "Another long password".toCharArray()));
        assertEquals("dispatcher", auth.login("dispatcher", PASSWORD.toCharArray()).username());
    }
    @Test void moreAccountsCanBeCreatedAndRoleIsChecked() {
        var auth = service(); setup(auth);
        auth.register(Role.RIDER, "nadia", "Nadia", PASSWORD.toCharArray(), PASSWORD.toCharArray());
        var rider = auth.login("nadia", PASSWORD.toCharArray(), Role.RIDER);
        assertFalse(rider.customerId().isEmpty());
        assertThrows(RuleViolation.class, () -> auth.login("nadia", PASSWORD.toCharArray(), Role.DISPATCHER));
    }
    @Test void passwordAndUsernameFailuresShareTheSameMessage() {
        var auth = service(); setup(auth);
        String wrongPassword = assertThrows(RuleViolation.class, () -> auth.login("dispatcher", "bad password".toCharArray())).getMessage();
        String missingUser = assertThrows(RuleViolation.class, () -> auth.login("nobody", PASSWORD.toCharArray())).getMessage();
        assertEquals(wrongPassword, missingUser);
    }
    @Test void storesOnlySaltedPasswordVerifier() {
        var auth = service(); setup(auth);
        var stored = new SqliteDatabase(dir.resolve("auth.db")).execute(s -> s.firstOperator().orElseThrow());
        assertNotEquals(PASSWORD, stored.password().hashBase64());
        assertEquals(600_000, stored.password().iterations());
        assertEquals(16, java.util.Base64.getDecoder().decode(stored.password().saltBase64()).length);
        assertEquals(32, java.util.Base64.getDecoder().decode(stored.password().hashBase64()).length);
        assertFalse(stored.toString().contains(PASSWORD));
    }
    @Test void randomSaltMakesRepeatedHashesDifferent() {
        var hasher = new Pbkdf2PasswordHasher(); var a = hasher.hash(PASSWORD.toCharArray()); var b = hasher.hash(PASSWORD.toCharArray());
        assertNotEquals(a.saltBase64(), b.saltBase64()); assertNotEquals(a.hashBase64(), b.hashBase64());
        assertTrue(hasher.matches(PASSWORD.toCharArray(), a)); assertFalse(hasher.matches("different".toCharArray(), a));
    }
    @Test void passwordMismatchAndShortPasswordsDoNotCreateAccount() {
        var auth = service();
        assertThrows(RuleViolation.class, () -> auth.register(Role.DISPATCHER, "dispatcher", "Operator", "short".toCharArray(), "short".toCharArray()));
        assertThrows(RuleViolation.class, () -> auth.register(Role.DISPATCHER, "dispatcher", "Operator", PASSWORD.toCharArray(), "Different password".toCharArray()));
        assertEquals(AuthMode.SETUP, auth.mode());
    }
    @ParameterizedTest @ValueSource(strings={"ab", "white space", "a';drop", "@account"})
    void invalidUsernameIsRejected(String username) {
        var auth = service();
        assertThrows(RuleViolation.class, () -> auth.register(Role.DISPATCHER, username, "Operator", PASSWORD.toCharArray(), PASSWORD.toCharArray()));
        assertEquals(AuthMode.SETUP, auth.mode());
    }
    @Test void longPasswordRejectedWithoutChangingAccount() {
        var auth = service();
        assertThrows(RuleViolation.class, () -> auth.register(Role.DISPATCHER, "dispatcher", "Operator", "x".repeat(129).toCharArray(), "x".repeat(129).toCharArray()));
        assertEquals(AuthMode.SETUP, auth.mode());
    }
    @Test void passwordWhitespaceIsSignificant() {
        var auth = service(); char[] spaced = (" " + PASSWORD + " ").toCharArray();
        auth.register(Role.DISPATCHER, "dispatcher", "Operator", spaced, spaced);
        assertThrows(RuleViolation.class, () -> auth.login("dispatcher", PASSWORD.toCharArray()));
        assertEquals("dispatcher", auth.login("dispatcher", spaced).username()); Arrays.fill(spaced, '\0');
    }
    @Test void throttleBlocksAndRecoversAfterThirtySeconds() {
        var clock = new MutableClock(); var auth = new AuthService(new SqliteDatabase(dir.resolve("auth.db")), new Pbkdf2PasswordHasher(), clock); setup(auth);
        for (int i = 0; i < 5; i++) { assertThrows(RuleViolation.class, () -> auth.login("dispatcher", "wrong".toCharArray())); }
        assertTrue(assertThrows(RuleViolation.class, () -> auth.login("dispatcher", PASSWORD.toCharArray())).getMessage().contains("30 seconds"));
        clock.now = clock.now.plusSeconds(30);
        assertEquals("dispatcher", auth.login("dispatcher", PASSWORD.toCharArray()).username());
    }
    @Test void successfulLoginResetsFailureCounter() {
        var auth = service(); setup(auth);
        for (int i = 0; i < 4; i++) { assertThrows(RuleViolation.class, () -> auth.login("dispatcher", "wrong".toCharArray())); }
        auth.login("dispatcher", PASSWORD.toCharArray());
        for (int i = 0; i < 4; i++) { assertThrows(RuleViolation.class, () -> auth.login("dispatcher", "wrong".toCharArray())); }
        assertEquals("dispatcher", auth.login("dispatcher", PASSWORD.toCharArray()).username());
    }
    @Test void concurrentSignUpCreatesAUsernameOnlyOnce() throws Exception {
        var first = service(); var second = service(); var pool = Executors.newFixedThreadPool(2); var start = new CountDownLatch(1);
        try {
            var a = pool.submit(() -> trySetup(first, "same", start)); var b = pool.submit(() -> trySetup(second, "same", start)); start.countDown();
            assertEquals(1, List.of(a.get(30, TimeUnit.SECONDS), b.get(30, TimeUnit.SECONDS)).stream().filter(Boolean::booleanValue).count());
            assertEquals(AuthMode.LOGIN, first.mode());
        } finally { pool.shutdownNow(); }
    }
    private boolean trySetup(AuthService auth, String user, CountDownLatch start) throws Exception {
        start.await();
        try { auth.register(Role.RIDER, user, "Operator", PASSWORD.toCharArray(), PASSWORD.toCharArray()); return true; }
        catch (RuleViolation ex) { return false; }
    }
    private static final class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-11-09T00:00:00Z");
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return this; }
        public Instant instant() { return now; }
    }
}
