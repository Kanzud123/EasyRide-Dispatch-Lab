package easyride.domain;

import java.util.Optional;

public final class Checks {
    private Checks() {}
    public static void require(boolean condition, String message) {
        Optional.of(condition).filter(Boolean::booleanValue)
                .orElseThrow(() -> new RuleViolation(message));
    }
    public static String text(String value, String field) {
        String clean = Optional.ofNullable(value).orElse("").strip();
        require(!clean.isEmpty() && clean.length() <= 120, field + " must have 1 to 120 characters.");
        return clean;
    }
}
