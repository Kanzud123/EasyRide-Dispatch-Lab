package easyride.ui;

import easyride.application.DispatchOperations;
import easyride.auth.*;
import javax.swing.*;
import java.awt.*;
import java.util.Optional;
import java.util.function.Function;

/** Root navigation switches between authentication and a disposable authenticated workspace. */
public final class EasyRideWindow extends JFrame {
    private final SessionManager sessions;
    private final Function<SessionHandle, DispatchOperations> dispatchFactory;
    private final CardLayout layout = new CardLayout();
    private final JPanel root = new JPanel(layout);
    private final AuthPanel authentication;
    private final AuthService accounts;
    private Optional<SessionHandle> login = Optional.empty();
    private Optional<WorkspacePanel> workspace = Optional.empty();
    public EasyRideWindow(AuthService auth, AuthMode mode, SessionManager sessions, Function<SessionHandle, DispatchOperations> factory) {
        this.sessions = sessions; dispatchFactory = factory; accounts = auth;
        setTitle("EasyRide 2.1 | Corporate transport workspace"); setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(Pictures.APP_LOGO);
        setMinimumSize(new Dimension(1100, 720));
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1360, screen.width), Math.min(880, screen.height)); setLocationRelativeTo(null);
        authentication = new AuthPanel(auth, mode, this::signedIn); root.add(authentication, "AUTH"); setContentPane(root); layout.show(root, "AUTH");
    }
    private void signedIn(Operator operator) {
        SessionHandle handle = sessions.open(operator); login = Optional.of(handle);
        WorkspacePanel next = new WorkspacePanel(dispatchFactory.apply(handle), accounts, sessions, handle, this::logout);
        workspace = Optional.of(next); root.add(next, "WORKSPACE"); layout.show(root, "WORKSPACE"); root.revalidate();
    }
    private void logout() {
        SessionHandle handle = login.orElseThrow(); sessions.logout(handle);
        workspace.ifPresent(page -> { page.close(); root.remove(page); }); workspace = Optional.empty(); login = Optional.empty();
        authentication.showLogin("You are signed out. Sign in to continue.", ""); layout.show(root, "AUTH"); root.revalidate(); root.repaint();
    }
    public Optional<PageId> activePage() { return workspace.map(WorkspacePanel::activePage); }
    @Override public void dispose() {
        authentication.close(); login.filter(sessions::isActive).ifPresent(sessions::logout); workspace.ifPresent(WorkspacePanel::close); super.dispose();
    }
}
