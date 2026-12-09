package easyride.ui;

import easyride.application.*;
import easyride.auth.AuthService;
import easyride.auth.Operator;
import easyride.auth.Role;
import easyride.auth.SessionHandle;
import easyride.auth.SessionManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class WorkspacePanel extends JPanel implements PageContext {
    private final DispatchOperations operations;
    private final CardLayout layout = new CardLayout();
    private final JPanel cards = new JPanel(layout);
    private final Map<PageId, AppPage> pages = new EnumMap<>(PageId.class);
    private final Map<PageId, JButton> navigation = new EnumMap<>(PageId.class);
    private final JTextField status = new JTextField("Loading saved data...");
    private final UiTasks tasks = new UiTasks(this::setBusy, this::showError);
    private final JButton logout, refresh;
    private final BookingPage booking;
    private final TripsPage trips;
    private final MatchingPage matching;
    private final Operator operator;
    private final AuthService accounts;
    private final SessionManager sessions;
    private final SessionHandle session;
    private final JLabel notice = new JLabel();
    private final Runnable unsubscribe;
    private static final Map<Role, List<PageId>> MENUS = Map.of(
            Role.DISPATCHER, List.of(PageId.OVERVIEW, PageId.TRIPS, PageId.RIDERS, PageId.FLEET),
            Role.RIDER, List.of(PageId.BOOKING, PageId.TRIPS, PageId.MATCHING),
            Role.DRIVER, List.of(PageId.TRIPS));
    private PageId active;
    WorkspacePanel(DispatchOperations operations, AuthService accounts, SessionManager sessions, SessionHandle session, Runnable onLogout) {
        super(new BorderLayout()); this.operations = operations; this.operator = session.operator(); this.accounts = accounts;
        this.sessions = sessions; this.session = session; setName("authenticated-workspace");
        booking = new BookingPage(this); trips = new TripsPage(this); matching = new MatchingPage(this);
        Map<PageId, AppPage> all = Map.of(PageId.OVERVIEW, new OverviewPage(this), PageId.BOOKING, booking, PageId.TRIPS, trips,
                PageId.MATCHING, matching, PageId.RIDERS, new RidersPage(this), PageId.FLEET, new FleetPage(this));
        List<PageId> allowed = MENUS.get(operator.role());
        allowed.forEach(id -> pages.put(id, all.get(id)));
        pages.forEach((id, page) -> cards.add(page, id.name()));
        JPanel sidebar = new JPanel(new BorderLayout(0, 25)); sidebar.setBackground(Theme.NAVY);
        sidebar.setPreferredSize(new Dimension(215, 500)); sidebar.setBorder(new EmptyBorder(27, 16, 22, 16));
        JLabel brand = new JLabel("EASYRIDE", Pictures.scaled(Pictures.SIDEBAR_LOGO, 40), SwingConstants.LEFT);
        brand.setForeground(Color.WHITE); brand.setFont(new Font("SansSerif", Font.BOLD, 25));
        sidebar.add(brand, BorderLayout.NORTH);
        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 10)); menu.setOpaque(false);
        for (PageId id : allowed) {
            JButton b = new JButton(id.title()); b.setUI(new javax.swing.plaf.basic.BasicButtonUI()); b.setOpaque(true); b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setForeground(Color.WHITE); b.setBackground(Theme.NAVY); b.setPreferredSize(new Dimension(180, 44));
            b.setBorder(new EmptyBorder(12, 14, 12, 8)); b.addActionListener(e -> safely(() -> navigate(id)));
            navigation.put(id, b); menu.add(b);
        }
        JPanel nav = new JPanel(new BorderLayout()); nav.setOpaque(false); nav.add(menu, BorderLayout.NORTH); sidebar.add(nav);
        JLabel version = new JLabel("Corporate transport / 2.1"); version.setForeground(new Color(185, 211, 219)); sidebar.add(version, BorderLayout.SOUTH);
        add(sidebar, BorderLayout.WEST);
        JPanel header = new JPanel(new BorderLayout()); header.setBackground(Color.WHITE); header.setBorder(new EmptyBorder(15, 22, 15, 22));
        Icon profile = Optional.of(operator.role()).filter(Role.DRIVER::equals)
                .map(role -> Pictures.scaled(Pictures.DRIVER_AVATAR, 34)).orElseGet(() -> Pictures.user(34));
        JLabel account = new JLabel("Signed in as " + operator.displayName() + "  |  Role: " + operator.role(), profile, SwingConstants.LEFT);
        account.setIconTextGap(10); account.setFont(new Font("SansSerif", Font.BOLD, 14)); header.add(account, BorderLayout.WEST);
        notice.setForeground(Theme.TEAL); notice.setHorizontalAlignment(SwingConstants.CENTER); header.add(notice, BorderLayout.CENTER);
        JPanel accountActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); accountActions.setOpaque(false);
        refresh = new JButton("Refresh data"); refresh.addActionListener(e -> refresh());
        logout = new JButton("Log out"); logout.addActionListener(e -> safely(onLogout));
        accountActions.add(refresh); accountActions.add(logout); header.add(accountActions, BorderLayout.EAST);
        JPanel main = new JPanel(new BorderLayout()); main.add(header, BorderLayout.NORTH); main.add(cards, BorderLayout.CENTER);
        status.setEditable(false); status.setBorder(new EmptyBorder(10, 20, 10, 20)); status.setBackground(Color.WHITE); status.setForeground(Theme.MUTED);
        main.add(status, BorderLayout.SOUTH); add(main, BorderLayout.CENTER); navigate(allowed.get(0));
        unsubscribe = operations.subscribe(trip -> SwingUtilities.invokeLater(() -> notice.setText("Trip update: " + trip.status())));
        refresh();
    }
    public DispatchOperations service() { return operations; }
    public BookingRequest bookingRequest() { return booking.request(); }
    public Operator operator() { return operator; }
    public AuthService accounts() { return accounts; }
    public void createDriverLogin(String driverId, String username, char[] password) {
        accounts.createFleetDriverLogin(sessions, session, driverId, username, password);
    }
    public PageId activePage() { return active; }
    public void navigate(PageId id) {
        pages.get(id).enter(); layout.show(cards, id.name()); active = id;
        navigation.values().forEach(b -> b.setBackground(Theme.NAVY)); navigation.get(id).setBackground(Theme.TEAL);
    }
    public void safely(Runnable action) { try { action.run(); } catch (RuntimeException ex) { showError(ex); } }
    public <T> void run(Supplier<T> action, Consumer<T> success) { tasks.run(action, success); }
    private record Mutation<T>(T value, DashboardSnapshot snapshot) {}
    public <T> void mutate(Supplier<T> action, Consumer<T> success, String message) {
        run(() -> new Mutation<>(action.get(), operations.snapshot()), result -> {
            render(result.snapshot()); success.accept(result.value()); status.setText(message);
        });
    }
    private void refresh() { run(operations::snapshot, this::render); }
    private void render(DashboardSnapshot snapshot) {
        pages.values().forEach(page -> page.render(snapshot));
        status.setText("Data refreshed. " + snapshot.trips().size() + " trips saved locally.");
    }
    private void setBusy(boolean busy) {
        navigation.values().forEach(b -> b.setEnabled(!busy)); logout.setEnabled(!busy); refresh.setEnabled(!busy);
        pages.values().forEach(page -> page.setBusy(busy));
    }
    public void selectTrip(String id) { navigate(PageId.TRIPS); trips.select(id); }
    public void showMatching(BookingRequest request, BookingPreview preview) { navigate(PageId.MATCHING); matching.accept(request, preview); }
    public void reportSaved(Path path) { status.setText("Report saved: " + path); }
    private void showError(Throwable ex) {
        status.setText("Action not completed.");
        JOptionPane.showMessageDialog(this, Optional.ofNullable(ex.getMessage()).orElse("Operation failed."), "EasyRide", JOptionPane.WARNING_MESSAGE);
    }
    public void close() { unsubscribe.run(); tasks.invalidate(); pages.clear(); cards.removeAll(); removeAll(); }
}
