package easyride.matching;

import easyride.domain.Driver;
import easyride.domain.GeoPoint;
import java.util.List;
public interface DriverMatchingStrategy {
    String name();
    String explanation();
    List<DriverCandidate> rank(GeoPoint pickup, List<Driver> drivers);
}
