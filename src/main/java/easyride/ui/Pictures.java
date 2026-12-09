package easyride.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.function.Consumer;

/** Car and user pictures drawn with Java 2D, so they stay sharp and need no image files. */
public final class Pictures {
    private Pictures() {}
    /** Both pictures are drawn on a 100 x 100 canvas and scaled to the requested size. */
    private static Icon icon(int size, Consumer<Graphics2D> painter) {
        return new Icon() {
            public int getIconWidth() { return size; }
            public int getIconHeight() { return size; }
            public void paintIcon(Component c, Graphics graphics, int x, int y) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.translate(x, y); g.scale(size / 100.0, size / 100.0);
                painter.accept(g); g.dispose();
            }
        };
    }
    public static Icon car(int size) {
        return icon(size, g -> {
            g.setColor(new Color(255, 183, 3));
            g.fillRoundRect(22, 22, 52, 36, 24, 24);
            g.fillRoundRect(4, 43, 92, 30, 18, 18);
            g.setColor(new Color(200, 232, 250));
            g.fillRoundRect(29, 28, 18, 17, 7, 7); g.fillRoundRect(51, 28, 18, 17, 7, 7);
            g.setColor(new Color(40, 48, 60));
            g.fillOval(15, 60, 24, 24); g.fillOval(62, 60, 24, 24);
            g.setColor(Color.LIGHT_GRAY);
            g.fillOval(23, 68, 8, 8); g.fillOval(70, 68, 8, 8);
            g.setColor(Color.WHITE); g.fillOval(87, 50, 8, 8);
        });
    }
    public static Icon user(int size) {
        return icon(size, g -> {
            g.setColor(Theme.TEAL); g.fillOval(0, 0, 100, 100);
            g.clip(new java.awt.geom.Ellipse2D.Double(0, 0, 100, 100));
            g.setColor(new Color(255, 214, 170)); g.fillOval(31, 17, 38, 40);
            g.setColor(Color.WHITE); g.fillOval(17, 62, 66, 60);
        });
    }
    static void decorate(JTable table, String column, Icon picture) {
        java.util.Collections.list(table.getColumnModel().getColumns()).stream()
                .filter(c -> column.equals(c.getHeaderValue()))
                .forEach(c -> c.setCellRenderer(new DefaultTableCellRenderer() {
                    @Override protected void setValue(Object value) { setIcon(picture); setIconTextGap(8); super.setValue(value); }
                }));
    }
}
