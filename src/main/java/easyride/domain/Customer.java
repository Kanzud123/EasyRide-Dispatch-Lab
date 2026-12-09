package easyride.domain;

public record Customer(String id, String name) {
    @Override public String toString() { return name; }
}
