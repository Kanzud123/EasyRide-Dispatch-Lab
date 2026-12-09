package easyride;

import easyride.application.*;
import easyride.auth.*;
import easyride.export.ReportExporter;
import easyride.fare.FarePolicy;
import easyride.matching.HighestRatedDriverStrategy;
import easyride.matching.NearestDriverStrategy;
import easyride.payment.*;
import easyride.state.TripLifecycle;
import easyride.storage.SqliteDatabase;
import easyride.ui.EasyRideWindow;
import easyride.ui.Theme;
import javax.swing.*;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.UUID;

public final class Main {
    private Main() {}
    public static void main(String[] args) {
        try {
            var database = new SqliteDatabase(Path.of(System.getProperty("easyride.db", "data/easyride.db")));
            Clock clock = Clock.systemUTC();
            var service = new RideService(database, new FarePolicy(), new TripLifecycle(),
                    List.of(new NearestDriverStrategy(), new HighestRatedDriverStrategy()),
                    List.of(new CashPayment(), new BkashPayment(), new UpayPayment()), clock, () -> UUID.randomUUID().toString());
            var reports = new ReportExporter(Path.of(System.getProperty("easyride.exports", "exports")));
            var auth = new AuthService(database, new Pbkdf2PasswordHasher(), clock);
            var sessions = new SessionManager(); AuthMode mode = auth.mode();
            SwingUtilities.invokeLater(() -> {
                Theme.install();
                new EasyRideWindow(auth, mode, sessions, handle -> new AuthenticatedDispatch(service, reports, sessions, handle)).setVisible(true);
            });
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, ex.getMessage(), "EasyRide could not start", JOptionPane.ERROR_MESSAGE));
        }
    }
}
