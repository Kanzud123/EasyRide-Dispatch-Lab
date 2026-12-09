package easyride.auth;

/** A rider or driver is linked to their own profile by its stable ID. */
public record Operator(String username, String displayName, Role role, String customerId, String driverId) {
    public Operator(String username, String displayName, Role role, String customerId) {
        this(username, displayName, role, customerId, "");
    }
}
