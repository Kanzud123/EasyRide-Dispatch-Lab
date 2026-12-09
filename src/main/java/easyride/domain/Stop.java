package easyride.domain;

import java.util.Objects;
public record Stop(String name, GeoPoint point) {
    public Stop { name = Checks.text(name, "Stop"); Objects.requireNonNull(point); }
    @Override public String toString() { return name; }
}
