package easyride.ui;

import easyride.application.DashboardSnapshot;
import easyride.auth.Role;
import easyride.domain.*;
import easyride.state.TripLifecycle;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

final class TripsPage extends AppPage {
    private final ReadOnlyTableModel model = new ReadOnlyTableModel("Trip", "Rider", "Driver", "Status", "Fare BDT", "Created");
    private final JTable trips = Theme.table(model);
    private final JTextField search = track(new JTextField(15));
    private final JComboBox<String> filter = track(new JComboBox<>(new String[]{"All", "REQUESTED", "EN_ROUTE", "COMPLETED", "CANCELLED"}));
    private final JTextArea details = Theme.textArea();
    private final JComboBox<String> method;
    private final JTextField number = track(new JTextField(11));
    private final TripLifecycle lifecycle = new TripLifecycle();
    private DashboardSnapshot data = new DashboardSnapshot(List.of(), List.of(), List.of(), List.of(), List.of());
    private List<Trip> visible = List.of();
    private final ListSelectionListener selection = e -> showDetails();
    private final JButton accept, complete, cancel, receipt;
    TripsPage(PageContext context) {
        super(context, PageId.TRIPS, "Select a trip to see its route, fare and available actions.");
        search.getAccessibleContext().setAccessibleName("Search trips");
        JPanel tools = row(new JLabel("Search"), search, filter,
                button("Export all CSV", () -> context.run(context.service()::exportTrips, context::reportSaved)));
        body.add(tools, BorderLayout.NORTH);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(trips), new JScrollPane(details));
        split.setResizeWeight(0.55); split.setDividerLocation(240); body.add(split, BorderLayout.CENTER);
        accept = Theme.primary(button("Accept trip", () -> change(context.service()::accept)));
        method = track(new JComboBox<>(context.service().paymentMethods().toArray(String[]::new)));
        method.setSelectedItem("Cash");
        method.getAccessibleContext().setAccessibleName("Payment method");
        number.getAccessibleContext().setAccessibleName("Mobile wallet number");
        complete = button("Complete / pay", () -> {
            String chosen = (String) method.getSelectedItem(), wallet = number.getText();
            change(id -> context.service().complete(id, chosen, wallet));
        });
        cancel = button("Cancel request", () -> change(context.service()::cancel));
        receipt = button("Save receipt", () -> { String id = requireTrip().id(); context.run(() -> context.service().receipt(id), context::reportSaved); });
        JLabel payWith = new JLabel("Pay with", Pictures.scaled(Pictures.WALLET_ICON, 22), SwingConstants.LEADING);
        payWith.setLabelFor(method);
        JPanel riderActions = row(cancel, payWith, method, new JLabel("bKash/Upay no."), number, complete);
        riderActions.setVisible(context.operator().role() == Role.RIDER);
        JPanel driverActions = row(accept, new JLabel("Accepting starts your journey to the pickup stop."));
        driverActions.setVisible(context.operator().role() == Role.DRIVER);
        JPanel actions = new JPanel(); actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS)); actions.setOpaque(false);
        actions.add(driverActions); actions.add(riderActions); actions.add(row(receipt));
        body.add(actions, BorderLayout.SOUTH);
        trips.getSelectionModel().addListSelectionListener(selection);
        filter.addActionListener(e -> renderRows());
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { renderRows(); }
            public void removeUpdate(DocumentEvent e) { renderRows(); }
            public void changedUpdate(DocumentEvent e) { renderRows(); }
        });
        showDetails();
    }
    private Optional<Trip> selected() {
        return Optional.of(trips.getSelectedRow()).filter(row -> row >= 0).map(trips::convertRowIndexToModel)
                .filter(row -> row < visible.size()).map(visible::get);
    }
    private Trip requireTrip() { return selected().orElseThrow(() -> new RuleViolation("Select a trip.")); }
    private void change(Function<String, Trip> action) {
        String id = requireTrip().id();
        context.mutate(() -> action.apply(id), changed -> select(id), "Trip updated and saved.");
    }
    public void render(DashboardSnapshot snapshot) {
        String id = selected().map(Trip::id).orElse(""); data = snapshot; renderRows(); selectVisible(id);
    }
    private void renderRows() {
        String term = search.getText().strip().toLowerCase(Locale.ROOT);
        String status = Objects.toString(filter.getSelectedItem(), "All");
        trips.getSelectionModel().removeListSelectionListener(selection); trips.clearSelection();
        List<Trip> matching = new ArrayList<>();
        new TripHistory(data.trips(), t -> (status.equals("All") || status.equals(t.status().name()))
                && (t.id() + " " + t.customerName() + " " + t.driverName()).toLowerCase(Locale.ROOT).contains(term))
                .forEach(matching::add);
        visible = List.copyOf(matching);
        model.replaceRows(visible.stream().map(t -> new Object[]{t.id().substring(0, Math.min(10, t.id().length())),
                t.customerName(), t.driverName(), t.status(), BigDecimal.valueOf(t.fare().poisha(), 2), t.createdAt()}).toList());
        trips.getSelectionModel().addListSelectionListener(selection); showDetails();
    }
    public void select(String id) { search.setText(""); filter.setSelectedItem("All"); selectVisible(id); }
    private void selectVisible(String id) {
        IntStream.range(0, visible.size()).filter(i -> visible.get(i).id().equals(id)).findFirst().stream()
                .map(trips::convertRowIndexToView).forEach(row -> trips.setRowSelectionInterval(row, row));
    }
    private void showDetails() {
        details.setText(selected().map(t -> "TRIP " + t.id() + "\n" + t.status() + "   " + t.pickup() + " to " + t.destination()
                + "\nRider: " + t.customerName() + "   Driver: " + t.driverName()
                + Optional.of(t.status()).filter(s -> s == TripStatus.REQUESTED).map(s -> "\nWaiting for driver acceptance.").orElse("")
                + "\nPolicy: " + t.strategy()
                + "\n\n" + t.fareBreakdown() + "\nQuoted total: " + t.fare() + "\nPayment: " + payment(t) + "\n\nEVENT HISTORY\n"
                + data.events().stream().filter(e -> e.tripId().equals(t.id())).map(e -> Theme.TIME.format(e.at()) + "   " + e.action() + " -> " + e.status())
                .collect(Collectors.joining("\n"))).orElse("Select a trip to see its details.\n\nThe assigned driver accepts a request to start pickup. The rider can cancel while waiting and pay at the end of the trip."));
        details.setCaretPosition(0); updateControls();
    }
    private String payment(Trip trip) {
        return data.payments().stream().filter(p -> p.tripId().equals(trip.id()))
                .map(p -> p.method() + " (" + p.reference() + ")").findFirst().orElse("Not paid yet");
    }
    protected void updateControls() {
        Set<TripAction> actions = selected().map(t -> lifecycle.allowed(t.status())).orElse(Set.of());
        boolean driver = context.operator().role() == Role.DRIVER;
        boolean rider = context.operator().role() == Role.RIDER;
        accept.setEnabled(!busy && driver && actions.contains(TripAction.ACCEPT));
        complete.setEnabled(!busy && rider && actions.contains(TripAction.COMPLETE));
        cancel.setEnabled(!busy && rider && actions.contains(TripAction.CANCEL));
        Optional.ofNullable(receipt).ifPresent(b -> b.setEnabled(!busy && selected().isPresent()));
    }
}
