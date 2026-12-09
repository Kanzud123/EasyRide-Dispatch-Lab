package easyride.ui;

import easyride.domain.*;
import java.util.List;
public final class DemoStops {
    private DemoStops() {}
    public static final List<Stop> ALL = List.of(
            new Stop("DU / TSC", new GeoPoint(23.7328, 90.3959)),
            new Stop("Dhanmondi 27", new GeoPoint(23.7516, 90.3740)),
            new Stop("Shahbag", new GeoPoint(23.7389, 90.3958)),
            new Stop("Mohakhali", new GeoPoint(23.7776, 90.4056)),
            new Stop("Farmgate", new GeoPoint(23.7574, 90.3903)));
}
