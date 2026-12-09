package easyride.ui;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.DoubleBinaryOperator;

/** Shared artwork loaded from the application classpath. */
public final class Pictures {
    static final BufferedImage APP_LOGO = read("app-logo.png");
    static final BufferedImage SIDEBAR_LOGO = read("sidebar-logo.png");
    static final BufferedImage DRIVER_AVATAR = read("driver-avatar.png");
    static final BufferedImage WALLET_ICON = read("wallet-icon.png");
    static final BufferedImage DASHBOARD_BANNER = read("dashboard-banner.jpg");
    static final BufferedImage MAP_PREVIEW = read("map-preview.png");
    private static final BufferedImage CAR = read("car-icon.png");
    private static final BufferedImage LOGIN_BACKGROUND = read("login-bg.jpg");

    private Pictures() {}
    private static BufferedImage read(String filename) {
        try (InputStream data = Objects.requireNonNull(Pictures.class.getResourceAsStream("/" + filename),
                "Missing EasyRide image: " + filename)) {
            return Objects.requireNonNull(ImageIO.read(data), "Unsupported EasyRide image: " + filename);
        } catch (IOException ex) {
            throw new UncheckedIOException("Cannot read EasyRide image: " + filename, ex);
        }
    }
    static Icon scaled(BufferedImage source, int width) {
        return new ImageIcon(source.getScaledInstance(width, -1, Image.SCALE_SMOOTH));
    }
    static JPanel loginBackground() { return imagePanel(LOGIN_BACKGROUND, 0, Math::max); }
    static JPanel illustration(BufferedImage source, int preferredHeight) {
        return imagePanel(source, preferredHeight, Math::min);
    }
    private static JPanel imagePanel(BufferedImage source, int preferredHeight, DoubleBinaryOperator scaleToArea) {
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                double scale = scaleToArea.applyAsDouble((double) getWidth() / source.getWidth(),
                        (double) getHeight() / source.getHeight());
                int width = (int) Math.round(source.getWidth() * scale);
                int height = (int) Math.round(source.getHeight() * scale);
                Graphics2D g = (Graphics2D) graphics.create();
                try {
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g.drawImage(source, (getWidth() - width) / 2, (getHeight() - height) / 2, width, height, this);
                } finally { g.dispose(); }
            }
        };
        panel.setPreferredSize(new Dimension(0, preferredHeight));
        panel.setBackground(Color.WHITE);
        return panel;
    }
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
    public static Icon car(int width) { return scaled(CAR, width); }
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
