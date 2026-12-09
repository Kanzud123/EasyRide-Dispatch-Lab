package easyride.domain;

/** A recoverable validation or business-rule failure shown to the operator. */
public final class RuleViolation extends RuntimeException {
    public RuleViolation(String message) { super(message); }
}
