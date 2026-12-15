/*
 * IP Management System (IPMS)
 * Author : Kamran Ilyas
 * Project: Semester project - December 2026
 * License: MIT
 */
import javax.swing.*;
import java.awt.*;

/** A flat panel with rounded corners and an optional border. */
public class RoundedPanel extends JPanel {

    private final int arc;
    private Color fillColor;
    private Color borderColor;
    private boolean shadow = false;

    public RoundedPanel(int arc) {
        this(arc, Theme.CARD, Theme.BORDER);
    }

    public RoundedPanel(int arc, Color fillColor, Color borderColor) {
        this.arc = arc;
        this.fillColor = fillColor;
        this.borderColor = borderColor;
        setOpaque(false);
    }

    public void setFillColor(Color c) {
        this.fillColor = c;
        repaint();
    }

    public void setBorderColor(Color c) {
        this.borderColor = c;
        repaint();
    }

    public void setShadow(boolean shadow) {
        this.shadow = shadow;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            if (shadow) {
                g2.setColor(new Color(15, 23, 42, 8));
                g2.fillRoundRect(1, 2, w - 2, h - 2, arc, arc);
                g2.setColor(new Color(15, 23, 42, 5));
                g2.fillRoundRect(0, 1, w, h - 1, arc, arc);
            }

            if (fillColor != null) {
                g2.setColor(fillColor);
                g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
            }

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            }
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
