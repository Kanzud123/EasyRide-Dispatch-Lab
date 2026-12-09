package easyride.ui;

import easyride.application.DashboardSnapshot;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

abstract class AppPage extends JPanel {
    protected final PageContext context;
    protected final JPanel body = new JPanel(new BorderLayout(18, 18));
    private final List<JComponent> controls = new ArrayList<>();
    protected boolean busy;
    AppPage(PageContext context, PageId id, String subtitle) {
        super(new BorderLayout(0, 24)); this.context = context;
        setName("page-" + id.name()); setBorder(new EmptyBorder(25, 25, 25, 25)); setBackground(Theme.BACKGROUND);
        body.setOpaque(false); add(Theme.heading(id.title(), subtitle), BorderLayout.NORTH); add(body, BorderLayout.CENTER);
    }
    protected <T extends JComponent> T track(T input) { controls.add(input); return input; }
    protected JButton button(String label, Runnable action) {
        JButton b = track(new JButton(label)); b.addActionListener(e -> context.safely(action)); return b;
    }
    protected JPanel row(JComponent... children) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4)); p.setOpaque(false);
        for (JComponent child : children) { p.add(child); } return p;
    }
    public void setBusy(boolean value) { busy = value; controls.forEach(c -> c.setEnabled(!value)); updateControls(); }
    protected void updateControls() {}
    public void enter() {}
    public void render(DashboardSnapshot snapshot) {}
}
