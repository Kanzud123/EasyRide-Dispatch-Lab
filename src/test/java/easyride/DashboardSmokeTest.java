package easyride;


import easyride.application.*;
import easyride.auth.*;
import easyride.domain.*;
import easyride.export.ReportExporter;
import easyride.storage.SqliteDatabase;
import easyride.ui.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/** Exercises real Swing components on the EDT without Windows mouse/keyboard automation. */
class DashboardSmokeTest {
    @TempDir Path dir;
    private static final String PASSWORD = "Example passphrase 2026!";
    private <T> T edt(Callable<T> operation) throws Exception {
        FutureTask<T> task = new FutureTask<>(operation); SwingUtilities.invokeAndWait(task); return task.get();
    }
    private Stream<Component> descendants(Component component) {
        return Stream.concat(Stream.of(component), Optional.of(component).filter(Container.class::isInstance)
                .map(Container.class::cast).stream().flatMap(c -> java.util.Arrays.stream(c.getComponents())).flatMap(this::descendants));
    }
    private AbstractButton button(EasyRideWindow frame, String label) {
        return descendants(frame).filter(Component::isShowing).filter(AbstractButton.class::isInstance).map(AbstractButton.class::cast)
                .filter(b -> label.equals(b.getText())).findFirst().orElseThrow();
    }
    private void click(EasyRideWindow frame, String label) throws Exception {
        edt(() -> { var button = button(frame, label); assertTrue(button.isEnabled(), label); button.doClick(); return null; });
    }
    private void input(EasyRideWindow frame, String accessibleName, String value) throws Exception {
        edt(() -> {
            var field = descendants(frame).filter(Component::isShowing).filter(JTextField.class::isInstance).map(JTextField.class::cast)
                    .filter(c -> accessibleName.equals(c.getAccessibleContext().getAccessibleName())).findFirst().orElseThrow();
            field.setText(value); return null;
        });
    }
    private void selectFirstRow(EasyRideWindow frame) throws Exception {
        edt(() -> {
            var table = descendants(frame).filter(Component::isShowing).filter(JTable.class::isInstance)
                    .map(JTable.class::cast).findFirst().orElseThrow();
            assertTrue(table.getRowCount() > 0); table.setRowSelectionInterval(0, 0); return null;
        });
    }
    private void await(Callable<Boolean> condition) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(25);
        while (!edt(condition) && System.nanoTime() < deadline) { Thread.sleep(30); }
        assertTrue(edt(condition), "Expected UI state did not arrive within 25 seconds.");
    }
    private boolean textVisible(EasyRideWindow frame, String text) {
        return descendants(frame).filter(Component::isShowing).anyMatch(c ->
                Optional.of(c).filter(JTextArea.class::isInstance).map(JTextArea.class::cast).map(JTextArea::getText).orElse("").contains(text)
                || Optional.of(c).filter(JLabel.class::isInstance).map(JLabel.class::cast).map(JLabel::getText).orElse("").contains(text));
    }
    private void capture(EasyRideWindow frame, String name) throws Exception {
        edt(() -> {
            Path folder = Path.of("target/gui-evidence"); Files.createDirectories(folder);
            var content = frame.getContentPane();
            BufferedImage image = new BufferedImage(content.getWidth(), content.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics(); content.paint(g); g.dispose();
            ImageIO.write(image, "png", folder.resolve(name + ".png").toFile()); return null;
        });
    }
    @Test void artworkIsReadableFromTheRuntimeClasspath() throws Exception {
        for (String name : List.of("app-logo.png", "sidebar-logo.png", "login-bg.jpg", "dashboard-banner.jpg",
                "map-preview.png", "driver-avatar.png", "car-icon.png", "wallet-icon.png")) {
            try (var stream = EasyRideWindow.class.getResourceAsStream("/" + name)) {
                assertNotNull(stream, name);
                assertNotNull(ImageIO.read(stream), name);
            }
        }
    }
    @Test void accountLoginLinkedPagesPaymentAndLogoutWorkTogether() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Requires a graphical session.");
        Path db = dir.resolve("ui.db"); var core = TestSupport.service(db); var database = new SqliteDatabase(db);
        var auth = new AuthService(database, new Pbkdf2PasswordHasher(), TestSupport.CLOCK); var sessions = new SessionManager();
        AuthMode mode = auth.mode();
        EasyRideWindow frame = edt(() -> {
            Theme.install(); var f = new EasyRideWindow(auth, mode, sessions,
                    handle -> new AuthenticatedDispatch(core, new ReportExporter(dir.resolve("exports")), sessions, handle));
            f.setVisible(true); return f;
        });
        try {
            assertTrue(edt(() -> frame.activePage().isEmpty())); capture(frame, "01-account-setup");
            input(frame, "Display name", "Kanzud Saiyara"); input(frame, "Create username", "kanzud");
            input(frame, "Create password (12-128 characters)", PASSWORD); input(frame, "Confirm password", PASSWORD);
            click(frame, "Create account"); await(() -> textVisible(frame, "Account created.")); capture(frame, "02-login");
            input(frame, "Password", "incorrect password"); click(frame, "Sign in");
            await(() -> textVisible(frame, "Username or password is incorrect.")); assertTrue(edt(() -> frame.activePage().isEmpty()));
            click(frame, "Driver sign in"); click(frame, "Create driver account");
            input(frame, "Display name", "Test driver"); input(frame, "Create username", "test-driver");
            input(frame, "Create password (12-128 characters)", PASSWORD); input(frame, "Confirm password", PASSWORD);
            click(frame, "Create account"); await(() -> textVisible(frame, "Account created."));
            click(frame, "Back to sign in"); input(frame, "Username", "kanzud");
            input(frame, "Password", PASSWORD); click(frame, "Sign in");
            await(() -> frame.activePage().equals(Optional.of(PageId.BOOKING)) && button(frame, "Book ride").isEnabled());
            assertTrue(edt(() -> textVisible(frame, "Role: Rider")));
            click(frame, "Preview fare"); await(() -> button(frame, "Book ride").isEnabled() && textVisible(frame, "TOTAL: BDT")); capture(frame, "03-booking");
            click(frame, "Compare drivers"); await(() -> frame.activePage().equals(Optional.of(PageId.MATCHING)) && button(frame, "Run comparison").isEnabled());
            capture(frame, "04-matching-lab");
            click(frame, "Book a ride"); click(frame, "Book ride");
            await(() -> frame.activePage().equals(Optional.of(PageId.TRIPS)) && textVisible(frame, "Waiting for driver acceptance."));
            assertFalse(edt(() -> button(frame, "Complete / pay").isEnabled()));
            assertThrows(ExecutionException.class, () -> edt(() -> button(frame, "Accept trip")));
            click(frame, "Log out"); click(frame, "Driver sign in");
            input(frame, "Driver username", "test-driver"); input(frame, "Driver password", PASSWORD);
            click(frame, "Sign in as driver");
            await(() -> frame.activePage().equals(Optional.of(PageId.TRIPS)) && button(frame, "Log out").isEnabled());
            selectFirstRow(frame); capture(frame, "driver-requests"); click(frame, "Accept trip");
            await(() -> textVisible(frame, "ACCEPT -> EN_ROUTE") && !button(frame, "Accept trip").isEnabled());
            click(frame, "Log out"); input(frame, "Username", "kanzud"); input(frame, "Password", PASSWORD); click(frame, "Sign in");
            await(() -> frame.activePage().equals(Optional.of(PageId.BOOKING)) && button(frame, "Trips & history").isEnabled());
            click(frame, "Trips & history"); selectFirstRow(frame);
            assertTrue(edt(() -> button(frame, "Complete / pay").isEnabled())); capture(frame, "05-pay");
            click(frame, "Complete / pay"); await(() -> button(frame, "Log out").isEnabled() && !button(frame, "Complete / pay").isEnabled());
            assertEquals("Cash", core.snapshot().payments().get(0).method()); capture(frame, "06-trips-history");
            click(frame, "Save receipt"); await(() -> button(frame, "Log out").isEnabled());
            try (var exports = Files.list(dir.resolve("exports"))) { assertEquals(1, exports.count()); }
            click(frame, "Log out"); assertTrue(edt(() -> frame.activePage().isEmpty()));
            assertFalse(edt(() -> descendants(frame).anyMatch(c -> "authenticated-workspace".equals(c.getName()))));
            click(frame, "Create new account");
            edt(() -> {
                descendants(frame).filter(Component::isShowing).filter(JComboBox.class::isInstance).map(JComboBox.class::cast)
                        .findFirst().orElseThrow().setSelectedItem(Role.DISPATCHER); return null;
            });
            input(frame, "Display name", "Office"); input(frame, "Create username", "office");
            input(frame, "Create password (12-128 characters)", PASSWORD); input(frame, "Confirm password", PASSWORD);
            click(frame, "Create account"); await(() -> textVisible(frame, "Account created."));
            input(frame, "Password", PASSWORD); click(frame, "Sign in");
            await(() -> frame.activePage().equals(Optional.of(PageId.OVERVIEW)) && button(frame, "Log out").isEnabled()); capture(frame, "07-overview");
            click(frame, "Riders"); capture(frame, "08-riders");
            click(frame, "Fleet"); capture(frame, "09-fleet");
            click(frame, "Trips & history"); assertTrue(edt(() -> descendants(frame).filter(Component::isShowing)
                    .filter(AbstractButton.class::isInstance).noneMatch(c -> "Book a ride".equals(((AbstractButton) c).getText())
                            || "Complete / pay".equals(((AbstractButton) c).getText()))));
        } finally { edt(() -> { frame.dispose(); return null; }); }
    }
}
