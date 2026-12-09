package easyride.auth;

import easyride.domain.Checks;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

/** Single-operator desktop throttle. State lasts for this application process. */
public final class LoginThrottle {
    private final Clock clock;
    private int failures;
    private Optional<Instant> blockedUntil = Optional.empty();
    public LoginThrottle(Clock clock) { this.clock = clock; }
    public void requireAllowed() {
        blockedUntil.filter(time -> !clock.instant().isBefore(time)).ifPresent(time -> reset());
        Checks.require(blockedUntil.isEmpty(), "Too many attempts. Wait 30 seconds before trying again.");
    }
    public void failed() {
        failures++;
        Optional.of(failures).filter(count -> count >= 5).ifPresent(count -> blockedUntil = Optional.of(clock.instant().plusSeconds(30)));
    }
    public void reset() { failures = 0; blockedUntil = Optional.empty(); }
}
