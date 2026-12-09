package easyride.ui;

import easyride.application.DashboardSnapshot;
import easyride.domain.Driver;
import easyride.domain.TripStatus;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

final class OverviewPage extends AppPage {
    private final JLabel ready = new JLabel("0"), active = new JLabel("0"), completed = new JLabel("0"), revenue = new JLabel("BDT 0.00");
    private final ReadOnlyTableModel recent = new ReadOnlyTableModel("Rider", "Driver", "Status", "Fare BDT", "Created");
    OverviewPage(PageContext context) {
        super(context, PageId.OVERVIEW, "Your fleet, active journeys and recent activity at a glance.");
        JPanel metrics = new JPanel(new GridLayout(1, 4, 14, 0)); metrics.setOpaque(false);
        metrics.add(metric("Drivers ready", ready)); metrics.add(metric("Active trips", active));
        metrics.add(metric("Completed", completed)); metrics.add(metric("Payments received", revenue));
        JPanel banner = Pictures.illustration(Pictures.DASHBOARD_BANNER, 124);
        banner.getAccessibleContext().setAccessibleName("Taxi and route markers");
        JTextArea intro = Theme.textArea(); intro.setColumns(24);
        intro.setText("Register riders under Riders and link existing drivers to a login under Fleet. Riders request and pay for trips. The assigned driver accepts each request.");
        JPanel welcome = new JPanel(new BorderLayout(8, 0)); welcome.setBackground(Color.WHITE);
        welcome.add(banner, BorderLayout.CENTER); welcome.add(intro, BorderLayout.EAST);
        JPanel summary = new JPanel(new BorderLayout(0, 12)); summary.setOpaque(false);
        summary.add(welcome, BorderLayout.NORTH); summary.add(metrics, BorderLayout.SOUTH);
        body.add(summary, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(0, 14)); center.setOpaque(false);
        center.add(row(Theme.primary(button("Open trip history", () -> context.navigate(PageId.TRIPS)))), BorderLayout.NORTH);
        center.add(new JScrollPane(Theme.table(recent)), BorderLayout.CENTER); body.add(center, BorderLayout.CENTER);
    }
    private JPanel metric(String title, JLabel value) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 10)); p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JLabel label = new JLabel(title); label.setForeground(Theme.MUTED);
        value.setFont(new Font("SansSerif", Font.BOLD, 26)); value.setForeground(Theme.TEAL); p.add(label); p.add(value); return p;
    }
    public void render(DashboardSnapshot s) {
        ready.setText(Long.toString(s.drivers().stream().filter(Driver::available).filter(Driver::hasLogin).count()));
        active.setText(Long.toString(s.trips().stream().filter(t -> List.of(TripStatus.REQUESTED, TripStatus.EN_ROUTE).contains(t.status())).count()));
        completed.setText(Long.toString(s.completed())); revenue.setText(s.revenue().toString());
        recent.replaceRows(s.trips().stream().limit(8).map(t -> new Object[]{t.customerName(), t.driverName(), t.status(),
                BigDecimal.valueOf(t.fare().poisha(), 2), t.createdAt()}).toList());
    }
}
