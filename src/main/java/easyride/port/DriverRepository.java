package easyride.port;

import easyride.domain.Driver;
import java.util.List;
public interface DriverRepository {
    List<Driver> drivers();
    void addDriver(Driver driver);
}
