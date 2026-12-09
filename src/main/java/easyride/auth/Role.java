package easyride.auth;

public enum Role {
    RIDER("Rider (User)"), DISPATCHER("Dispatcher"), DRIVER("Driver");
    private final String label;
    Role(String label) { this.label = label; }
    @Override public String toString() { return label; }
}
