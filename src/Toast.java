/*
 * IP Management System (IPMS)
 * Author : Kamran Ilyas
 * Project: Semester project - December 2026
 * License: MIT
 */
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Small dark notification that appears at the bottom-right of the main window. */
public final class Toast {

    public enum Type { SUCCESS, ERROR, INFO }

    private static JWindow active;

    private Toast() {}

    public static void show(Component parent, String message, Type type) {
        Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        if (owner == null) {
            return;
        }
        if (active != null) {
            active.dispose();
            active = null;
        }

        Color accent;
        String icon;
        switch (type) {
            case ERROR:
                accent = new Color(0xF87171);
                icon = "alert";
                break;
            case INFO:
                accent = new Color(0x60A5FA);
                icon = "info";
                break;
            default:
                accent = new Color(0x34D399);
                icon = "check";
                break;
        }

        JWindow window = new JWindow(owner);
        try {
            window.setBackground(new Color(0, 0, 0, 0));
        } catch (Exception ignored) {
        }

        JPanel panel = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x0F172A));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 16, 12, 18));

        JLabel iconLabel = new JLabel(Icons.of(icon, accent, 18));
        JLabel textLabel = new JLabel(message);
        textLabel.setFont(Theme.font(Font.PLAIN, 13));
        textLabel.setForeground(Color.WHITE);

        panel.add(iconLabel, BorderLayout.WEST);
        panel.add(textLabel, BorderLayout.CENTER);

        window.setContentPane(panel);
        window.pack();
        window.setFocusableWindowState(false);

        try {
            Point p = owner.getLocationOnScreen();
            int x = p.x + owner.getWidth() - window.getWidth() - 28;
            int y = p.y + owner.getHeight() - window.getHeight() - 28;
            window.setLocation(Math.max(0, x), Math.max(0, y));
        } catch (Exception ignored) {
        }

        window.setVisible(true);
        active = window;

        Timer timer = new Timer(2400, e -> {
            window.dispose();
            if (active == window) {
                active = null;
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    public static void success(Component parent, String message) {
        show(parent, message, Type.SUCCESS);
    }

    public static void error(Component parent, String message) {
        show(parent, message, Type.ERROR);
    }
}
