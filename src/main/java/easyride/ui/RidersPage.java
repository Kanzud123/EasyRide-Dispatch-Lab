package easyride.ui;

import easyride.application.DashboardSnapshot;
import easyride.auth.Role;
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

final class RidersPage extends AppPage {
    private final JTextField name = track(new JTextField());
    private final JTextField username = track(new JTextField());
    private final JPasswordField password = track(new JPasswordField());
    private final ReadOnlyTableModel riders = new ReadOnlyTableModel("Rider", "Trips", "Total paid BDT");
    RidersPage(PageContext context) {
        super(context, PageId.RIDERS, "Register riders and review their travel history.");
        JPanel fields = new JPanel(new GridLayout(1, 3, 14, 0)); fields.setOpaque(false);
        fields.add(Theme.field("Rider name", name)); fields.add(Theme.field("Rider username", username));
        fields.add(Theme.field("Rider password (12+ characters)", password));
        JPanel registration = new JPanel(new BorderLayout(0, 14)); registration.setOpaque(false);
        registration.add(fields);
        registration.add(row(new JLabel(Pictures.user(40)), Theme.primary(button("Register rider", this::register))), BorderLayout.SOUTH);
        body.add(Theme.padded(registration), BorderLayout.NORTH);
        body.add(new JScrollPane(Theme.table(riders)), BorderLayout.CENTER);
        body.add(new JLabel("The rider signs in with this username and password."), BorderLayout.SOUTH);
    }
    private void register() {
        String login = username.getText(), display = name.getText(); char[] secret = password.getPassword();
        context.mutate(() -> {
            try { context.accounts().register(Role.RIDER, login, display, secret, secret); return display; }
            finally { Arrays.fill(secret, '\0'); }
        }, done -> { name.setText(""); username.setText(""); password.setText(""); }, "Rider registered. They can sign in now.");
    }
    public void render(DashboardSnapshot s) {
        riders.replaceRows(s.customers().stream().map(c -> new Object[]{c.name(),
                s.trips().stream().filter(t -> t.customerId().equals(c.id())).count(),
                java.math.BigDecimal.valueOf(s.payments().stream().filter(p -> p.customerId().equals(c.id()))
                        .mapToLong(p -> p.amount().poisha()).sum(), 2)}).toList());
    }
}
