package easyride.port;

import easyride.application.DashboardSnapshot;
import easyride.domain.Trip;
import java.nio.file.Path;
import java.util.List;
public interface ReportWriter {
    Path trips(List<Trip> trips);
    Path receipt(Trip trip, DashboardSnapshot snapshot);
}
