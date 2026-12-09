package easyride.ui;

import easyride.auth.*;
import easyride.domain.Stop;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

final class AuthPanel extends JPanel {
    private static final Map<Role, AuthMode> SIGN_IN = Map.of(
            Role.RIDER, AuthMode.LOGIN, Role.DISPATCHER, AuthMode.LOGIN, Role.DRIVER, AuthMode.DRIVER_LOGIN);
    private final AuthService auth;
    private final Consumer<Operator> signedIn;
    private final CardLayout layout = new CardLayout();
    private final JPanel forms = new JPanel(layout);
    private final List<JComponent> controls = new ArrayList<>();
    private final JTextArea message = new JTextArea(" ");
    private final JTextField loginUser = new JTextField();
    private final JPasswordField loginPassword = new JPasswordField();
    private final JTextField driverUser = new JTextField();
    private final JPasswordField driverPassword = new JPasswordField();
    private final JTextField setupUser = new JTextField();
    private final JTextField displayName = new JTextField();
    private final JComboBox<Role> loginRole = new JComboBox<>(new Role[]{Role.RIDER, Role.DISPATCHER});
    private final JComboBox<Role> setupRole = new JComboBox<>(Role.values());
    private final JComboBox<Stop> startingStop = new JComboBox<>(DemoStops.ALL.toArray(Stop[]::new));
    private final JPasswordField setupPassword = new JPasswordField(), confirm = new JPasswordField();
    private final UiTasks tasks = new UiTasks(this::setBusy, this::error);
    AuthPanel(AuthService auth, AuthMode mode, Consumer<Operator> signedIn) {
        super(new GridLayout(1, 2)); this.auth = auth; this.signedIn = signedIn; setName("authentication-pages");
        JPanel brand = new JPanel(new BorderLayout()); brand.add(Pictures.loginBackground(), BorderLayout.CENTER);
        JPanel identity = new JPanel(new BorderLayout(16, 0)); identity.setBackground(Theme.NAVY);
        identity.setBorder(new EmptyBorder(18, 28, 18, 28));
        identity.add(new JLabel(Pictures.scaled(Pictures.APP_LOGO, 58)), BorderLayout.WEST);
        JPanel words = new JPanel(new GridLayout(2, 1)); words.setOpaque(false);
        JLabel title = new JLabel("EASYRIDE"); title.setFont(new Font("SansSerif", Font.BOLD, 30)); title.setForeground(Color.WHITE);
        JLabel intro = new JLabel("Your company transport workspace"); intro.setForeground(new Color(185, 211, 219));
        words.add(title); words.add(intro); identity.add(words, BorderLayout.CENTER);
        brand.add(identity, BorderLayout.SOUTH); add(brand);
        forms.setBackground(Theme.BACKGROUND); forms.add(loginForm(), AuthMode.LOGIN.name());
        forms.add(driverLoginForm(), AuthMode.DRIVER_LOGIN.name());
        JScrollPane signup = new JScrollPane(setupForm(), JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        signup.setBorder(null); signup.getViewport().setOpaque(false); signup.setOpaque(false);
        forms.add(signup, AuthMode.SETUP.name());
        JPanel access = new JPanel(new BorderLayout()); access.setBackground(Theme.BACKGROUND);
        access.add(forms, BorderLayout.CENTER); message.setBorder(new EmptyBorder(5, 25, 25, 25)); message.setForeground(new Color(159, 43, 57));
        message.setEditable(false); message.setOpaque(false); message.setLineWrap(true); message.setWrapStyleWord(true); message.setRows(2);
        access.add(message, BorderLayout.SOUTH); add(access); layout.show(forms, mode.name());
    }
    private JPanel surround(JPanel form) {
        JPanel centered = new JPanel(new GridBagLayout()); centered.setOpaque(false);
        form.setAlignmentX(Component.CENTER_ALIGNMENT); centered.add(form); return centered;
    }
    private JPanel form(String title, String subtitle) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false);
        p.add(Box.createHorizontalStrut(430)); p.add(Theme.heading(title, subtitle)); p.add(Box.createVerticalStrut(22)); return p;
    }
    private JPanel field(JPanel panel, String label, JComponent input) {
        controls.add(input); JPanel box = Theme.field(label, input);
        box.setBorder(new EmptyBorder(0, 0, 12, 0)); box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        panel.add(box); return box;
    }
    private JButton button(String text, Runnable action) {
        JButton button = Theme.primary(new JButton(text)); controls.add(button);
        button.setPreferredSize(new Dimension(430, 42)); button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.addActionListener(e -> { try { action.run(); } catch (RuntimeException ex) { error(ex); } }); return button;
    }
    private JPanel loginForm() {
        JPanel panel = form("Welcome back", "Sign in to book rides or manage the fleet.");
        field(panel, "Sign in as", loginRole); field(panel, "Username", loginUser); field(panel, "Password", loginPassword);
        Runnable submit = () -> login(loginUser, loginPassword, (Role) loginRole.getSelectedItem());
        panel.add(button("Sign in", submit)); panel.add(Box.createVerticalStrut(12));
        panel.add(button("Driver sign in", () -> show(AuthMode.DRIVER_LOGIN))); panel.add(Box.createVerticalStrut(12));
        panel.add(button("Create new account", () -> { setupRole.setSelectedItem(loginRole.getSelectedItem()); show(AuthMode.SETUP); }));
        loginPassword.addActionListener(e -> submit.run()); return surround(panel);
    }
    private JPanel driverLoginForm() {
        JPanel panel = form("Driver sign in", "Sign in to see and accept your assigned ride requests.");
        field(panel, "Driver username", driverUser); field(panel, "Driver password", driverPassword);
        Runnable submit = () -> login(driverUser, driverPassword, Role.DRIVER);
        panel.add(button("Sign in as driver", submit)); panel.add(Box.createVerticalStrut(12));
        panel.add(button("Create driver account", () -> { setupRole.setSelectedItem(Role.DRIVER); show(AuthMode.SETUP); }));
        panel.add(Box.createVerticalStrut(12)); panel.add(button("Back to sign in", () -> show(AuthMode.LOGIN)));
        driverPassword.addActionListener(e -> submit.run()); return surround(panel);
    }
    private JPanel setupForm() {
        JPanel panel = form("Create a new account", "Choose how you will use EasyRide.");
        field(panel, "Account type", setupRole); field(panel, "Display name", displayName); field(panel, "Create username", setupUser);
        JPanel stopField = field(panel, "Driver starting stop", startingStop);
        stopField.setVisible(false);
        setupRole.addActionListener(e -> stopField.setVisible(setupRole.getSelectedItem() == Role.DRIVER));
        field(panel, "Create password (12-128 characters)", setupPassword); field(panel, "Confirm password", confirm);
        panel.add(button("Create account", this::setup)); panel.add(Box.createVerticalStrut(12));
        panel.add(button("Back to sign in", () -> show(SIGN_IN.get((Role) setupRole.getSelectedItem())))); return surround(panel);
    }
    private void show(AuthMode mode) {
        loginPassword.setText(""); driverPassword.setText(""); setupPassword.setText(""); confirm.setText("");
        layout.show(forms, mode.name()); message.setText(" ");
    }
    private void login(JTextField userField, JPasswordField secret, Role role) {
        String username = userField.getText(); char[] password = secret.getPassword(); secret.setText("");
        message.setText("Signing in...");
        tasks.run(() -> { try { return auth.login(username, password, role); } finally { Arrays.fill(password, '\0'); } }, signedIn);
    }
    private void setup() {
        String username = setupUser.getText(), name = displayName.getText();
        char[] password = setupPassword.getPassword(), confirmation = confirm.getPassword(); setupPassword.setText(""); confirm.setText("");
        Role role = (Role) setupRole.getSelectedItem();
        var point = Optional.ofNullable((Stop) startingStop.getSelectedItem()).map(Stop::point);
        tasks.run(() -> {
            try { auth.register(role, username, name, password, confirmation, point); return username; }
            finally { Arrays.fill(password, '\0'); Arrays.fill(confirmation, '\0'); }
        }, user -> showLogin("Account created. Sign in to continue.", user, role));
    }
    public void showLogin(String text, String username) {
        showLogin(text, username, Role.RIDER);
    }
    private void showLogin(String text, String username, Role role) {
        show(SIGN_IN.get(role));
        loginRole.setSelectedItem(role); loginUser.setText(username); driverUser.setText(username);
        setupUser.setText(""); displayName.setText(""); message.setForeground(Theme.TEAL); message.setText(text);
    }
    public void close() { tasks.invalidate(); loginPassword.setText(""); driverPassword.setText(""); setupPassword.setText(""); confirm.setText(""); }
    private void setBusy(boolean busy) { controls.forEach(c -> c.setEnabled(!busy)); }
    private void error(Throwable ex) {
        message.setForeground(new Color(159, 43, 57)); message.setText(Optional.ofNullable(ex.getMessage()).orElse("Sign-in action failed."));
    }
}
