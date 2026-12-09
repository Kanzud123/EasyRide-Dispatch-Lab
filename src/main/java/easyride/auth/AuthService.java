package easyride.auth;

import easyride.domain.Checks;
import easyride.domain.Customer;
import easyride.domain.Driver;
import easyride.domain.GeoPoint;
import easyride.port.Store;
import easyride.domain.RuleViolation;
import easyride.port.UnitOfWork;
import java.time.Clock;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.Optional;
import java.util.UUID;

/** Owns credential rules and persistence, independently of Swing. */
public final class AuthService {
    private record Profile(String name, String customerId, String driverId) {
        static Profile forDriver(Driver driver) { return new Profile(driver.name(), "", driver.id()); }
    }
    @FunctionalInterface private interface ProfileFactory {
        Profile create(Store store, String name, Optional<GeoPoint> startingPoint);
    }
    private static final Map<Role, ProfileFactory> PROFILES = Map.of(
            Role.DISPATCHER, (store, name, point) -> new Profile(name, "", ""),
            Role.RIDER, (store, name, point) -> {
                var rider = new Customer("C-" + UUID.randomUUID(), name);
                store.addCustomer(rider);
                return new Profile(name, rider.id(), "");
            },
            Role.DRIVER, (store, name, point) -> {
                var driver = new Driver("D-" + UUID.randomUUID(), name, 0,
                        point.orElseThrow(() -> new RuleViolation("Choose the driver's starting stop.")), true);
                store.addDriver(driver);
                return Profile.forDriver(driver);
            });
    private final UnitOfWork database;
    private final PasswordHasher hasher;
    private final Clock clock;
    private final LoginThrottle throttle;
    private final PasswordDigest dummy;
    public AuthService(UnitOfWork database, PasswordHasher hasher, Clock clock) {
        this.database = database; this.hasher = hasher; this.clock = clock;
        throttle = new LoginThrottle(clock);
        char[] temporary = UUID.randomUUID().toString().toCharArray();
        try { dummy = hasher.hash(temporary); }
        finally { Arrays.fill(temporary, '\0'); }
    }
    public AuthMode mode() {
        return database.execute(s -> s.firstOperator().map(account -> AuthMode.LOGIN).orElse(AuthMode.SETUP));
    }
    public void register(Role role, String username, String displayName, char[] password, char[] confirmation) {
        register(role, username, displayName, password, confirmation, Optional.empty());
    }
    public void register(Role role, String username, String displayName, char[] password, char[] confirmation,
                         Optional<GeoPoint> startingPoint) {
        String name = Checks.text(displayName, "Display name");
        createAccount(role, username, password, confirmation, s -> PROFILES.get(role).create(s, name, startingPoint));
    }
    public void createFleetDriverLogin(SessionManager sessions, SessionHandle session, String driverId,
                                       String username, char[] password) {
        sessions.use(session, () -> {
            Checks.require(session.operator().role() == Role.DISPATCHER, "Only a dispatcher can link an existing fleet driver.");
            createAccount(Role.DRIVER, username, password, password, s -> {
                Driver driver = s.drivers().stream().filter(d -> d.id().equals(driverId)).findFirst()
                        .orElseThrow(() -> new RuleViolation("Select a fleet driver."));
                Checks.require(!driver.hasLogin(), "This driver already has a login.");
                return Profile.forDriver(driver);
            });
            return null;
        });
    }
    private void createAccount(Role role, String username, char[] password, char[] confirmation, Function<Store, Profile> profile) {
        String login = normalize(username);
        Checks.require(login.matches("[a-z0-9][a-z0-9._-]{2,39}"), "Username must be 3-40 letters, digits, dots, underscores or hyphens.");
        Checks.require(password.length >= 12 && password.length <= 128, "Use a password or passphrase with 12-128 characters.");
        Checks.require(Arrays.equals(password, confirmation), "Passwords do not match.");
        PasswordDigest digest = hasher.hash(password);
        database.execute(s -> {
            Checks.require(s.operator(login).isEmpty(), "This username is already taken.");
            Profile owner = profile.apply(s);
            s.addOperator(new StoredOperator(login, owner.name(), digest, clock.instant(), role, owner.customerId(), owner.driverId()));
            return true;
        });
    }
    public synchronized Operator login(String username, char[] password) {
        throttle.requireAllowed();
        Checks.require(password.length <= 128, "Username or password is incorrect.");
        Optional<StoredOperator> stored = database.execute(s -> s.operator(normalize(username)));
        boolean verified = hasher.matches(password, stored.map(StoredOperator::password).orElse(dummy));
        Optional.of(verified && stored.isPresent()).filter(Boolean::booleanValue).orElseThrow(() -> {
            throttle.failed(); return new RuleViolation("Username or password is incorrect.");
        });
        throttle.reset();
        return stored.map(a -> new Operator(a.username(), a.displayName(), a.role(), a.customerId(), a.driverId())).orElseThrow();
    }
    public Operator login(String username, char[] password, Role expected) {
        Operator operator = login(username, password);
        Checks.require(operator.role() == expected, "This is a " + operator.role() + " account. Use the matching sign-in option.");
        return operator;
    }
    private String normalize(String username) { return Optional.ofNullable(username).orElse("").strip().toLowerCase(Locale.ROOT); }
}
