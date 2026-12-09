package easyride.ui;

import easyride.application.DashboardSnapshot;
import easyride.domain.*;
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

final class FleetPage extends AppPage {
    private final JTextField name = track(new JTextField());
    private final JTextField rating = track(new JTextField("4.5"));
    private final JTextField latitude = track(new JTextField("23.7400"));
    private final JTextField longitude = track(new JTextField("90.3900"));
    private final ReadOnlyTableModel drivers = new ReadOnlyTableModel("Driver", "Rating", "Free", "Has login", "Latitude", "Longitude");
    private final JTable table = Theme.table(drivers);
    private final JTextField username = track(new JTextField(12));
    private final JPasswordField password = track(new JPasswordField(14));
    private final JButton createLogin;
    private List<Driver> fleet = List.of();
    FleetPage(PageContext context) {
        super(context, PageId.FLEET, "View availability and register a driver for your local fleet.");
        JPanel fields = new JPanel(new GridLayout(1, 4, 14, 0)); fields.setOpaque(false);
        fields.add(Theme.field("Driver name", name)); fields.add(Theme.field("Rating (0-5)", rating));
        fields.add(Theme.field("Latitude", latitude)); fields.add(Theme.field("Longitude", longitude));
        JPanel registration = new JPanel(new BorderLayout(0, 14)); registration.setOpaque(false);
        registration.add(fields); registration.add(row(new JLabel(Pictures.car(48)), Theme.primary(button("Register driver", this::register))), BorderLayout.SOUTH);
        body.add(Theme.padded(registration), BorderLayout.NORTH); body.add(new JScrollPane(table), BorderLayout.CENTER);
        createLogin = button("Create driver login", this::createLogin);
        JPanel credentials = new JPanel(new GridLayout(1, 2, 12, 0)); credentials.setOpaque(false);
        credentials.add(Theme.field("Driver username", username));
        credentials.add(Theme.field("Driver password (12-128 characters)", password));
        JPanel login = new JPanel(new BorderLayout(0, 8)); login.setOpaque(false);
        login.add(new JLabel("Select an existing driver without a login to give them access to their trips."), BorderLayout.NORTH);
        login.add(credentials, BorderLayout.CENTER); login.add(row(createLogin), BorderLayout.SOUTH);
        body.add(Theme.padded(login), BorderLayout.SOUTH);
        table.getSelectionModel().addListSelectionListener(e -> updateControls());
        updateControls();
    }
    private void register() {
        try {
            String driverName = name.getText(); double driverRating = Double.parseDouble(rating.getText().strip());
            GeoPoint point = new GeoPoint(Double.parseDouble(latitude.getText().strip()), Double.parseDouble(longitude.getText().strip()));
            context.mutate(() -> context.service().registerDriver(driverName, driverRating, point), d -> name.setText(""), "Driver added. Select the driver and create a login to enable ride requests.");
        } catch (NumberFormatException ex) { throw new RuleViolation("Enter numeric rating, latitude and longitude values."); }
    }
    public void render(DashboardSnapshot s) {
        fleet = s.drivers();
        drivers.replaceRows(fleet.stream().map(d -> new Object[]{d.name(), d.rating(), d.available(), d.hasLogin(), d.point().latitude(), d.point().longitude()}).toList());
        updateControls();
    }
    private Optional<Driver> selectedDriver() {
        return Optional.of(table.getSelectedRow()).filter(row -> row >= 0).map(table::convertRowIndexToModel)
                .filter(row -> row < fleet.size()).map(fleet::get);
    }
    protected void updateControls() {
        createLogin.setEnabled(!busy && selectedDriver().filter(d -> !d.hasLogin()).isPresent());
    }
    private void createLogin() {
        Driver driver = selectedDriver().orElseThrow(() -> new RuleViolation("Select a driver."));
        String login = username.getText(); char[] secret = password.getPassword(); password.setText("");
        context.mutate(() -> {
            try { context.createDriverLogin(driver.id(), login, secret); return driver; }
            finally { Arrays.fill(secret, '\0'); }
        }, saved -> username.setText(""), "Driver login created for " + driver.name() + ".");
    }
}
