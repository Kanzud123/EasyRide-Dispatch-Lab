package easyride.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class Theme {
    public static final Color NAVY = new Color(19, 37, 57);
    public static final Color TEAL = new Color(0, 115, 119);
    public static final Color BACKGROUND = new Color(241, 245, 249);
    public static final Color MUTED = new Color(83, 101, 119);
    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm").withZone(ZoneId.systemDefault());
    private Theme() {}
    public static void install() {
        Font font = new Font("SansSerif", Font.PLAIN, 14);
        for (String key : List.of("Label.font", "Button.font", "TextField.font", "PasswordField.font", "ComboBox.font",
                "Table.font", "TableHeader.font", "CheckBox.font", "TextArea.font", "OptionPane.messageFont", "TitledBorder.font")) {
            UIManager.put(key, font);
        }
    }
    public static JPanel heading(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout(0, 7)); p.setOpaque(false);
        JLabel h = new JLabel(title); h.setFont(new Font("SansSerif", Font.BOLD, 28)); h.setForeground(NAVY);
        JLabel sub = new JLabel(subtitle); sub.setForeground(MUTED);
        p.add(h, BorderLayout.NORTH); p.add(sub, BorderLayout.CENTER); return p;
    }
    public static JPanel field(String label, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 6)); p.setOpaque(false);
        JLabel text = new JLabel(label); text.setLabelFor(input);
        input.getAccessibleContext().setAccessibleName(label);
        input.setPreferredSize(new Dimension(250, 36));
        p.add(text, BorderLayout.NORTH); p.add(input, BorderLayout.CENTER); return p;
    }
    public static JTextArea textArea() {
        JTextArea text = new JTextArea(); text.setEditable(false); text.setLineWrap(true); text.setWrapStyleWord(true);
        text.setFont(new Font("SansSerif", Font.PLAIN, 16)); text.setMargin(new Insets(15, 15, 15, 15)); return text;
    }
    public static JTable table(ReadOnlyTableModel model) {
        JTable t = new JTable(model); t.setRowHeight(34); t.setAutoCreateRowSorter(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); t.setFillsViewportHeight(true);
        t.getTableHeader().setReorderingAllowed(false);
        t.setDefaultRenderer(Instant.class, new DefaultTableCellRenderer() {
            @Override protected void setValue(Object value) { setText(TIME.format((Instant) value)); }
        });
        Pictures.decorate(t, "Driver", Pictures.scaled(Pictures.DRIVER_AVATAR, 26));
        Pictures.decorate(t, "Rider", Pictures.user(22));
        return t;
    }
    public static JButton primary(JButton button) {
        // The basic button UI paints our colours on every platform, including macOS.
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI()); button.setOpaque(true);
        button.setBorder(new EmptyBorder(9, 18, 9, 18));
        button.setBackground(TEAL); button.setForeground(Color.WHITE); return button;
    }
    public static JPanel padded(JComponent child) {
        JPanel panel = new JPanel(new BorderLayout()); panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(18, 18, 18, 18)); panel.add(child); return panel;
    }
}
