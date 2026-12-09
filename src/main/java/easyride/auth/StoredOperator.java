package easyride.auth;

import java.time.Instant;
public record StoredOperator(String username, String displayName, PasswordDigest password, Instant createdAt,
                             Role role, String customerId, String driverId) {}
