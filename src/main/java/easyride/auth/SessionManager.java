package easyride.auth;

import easyride.domain.RuleViolation;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/** An operation already holding this monitor finishes before logout returns. */
public final class SessionManager {
    private volatile Optional<SessionHandle> active = Optional.empty();
    public synchronized SessionHandle open(Operator operator) {
        SessionHandle handle = new SessionHandle(UUID.randomUUID().toString(), operator);
        active = Optional.of(handle); return handle;
    }
    public synchronized <T> T use(SessionHandle handle, Supplier<T> operation) {
        require(handle); return operation.get();
    }
    public synchronized void logout(SessionHandle handle) { require(handle); active = Optional.empty(); }
    public boolean isActive(SessionHandle handle) { return active.filter(current -> current.equals(handle)).isPresent(); }
    private void require(SessionHandle handle) {
        active.filter(current -> current.equals(handle)).orElseThrow(() -> new RuleViolation("Your session has ended. Please sign in again."));
    }
}
