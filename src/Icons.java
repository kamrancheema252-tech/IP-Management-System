/*
 * IP Management System (IPMS)
 * Author : Kamran Ilyas
 * Project: Semester project - December 2026
 * License: MIT
 */
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Small vector icon set drawn with Java2D so no external icon files are needed. */
public final class Icons {

    private Icons() {}

    public static Icon of(String name, Color color, int size) {
        return new Icon() {
            @Override public int getIconWidth()  { return size; }
            @Override public int getIconHeight() { return size; }
            @Override public void paintIcon(Component c, Graphics g0, int x, int y) {
                Graphics2D g = (Graphics2D) g0.create();
                try {
                    g.translate(x, y);
                    g.scale(size / 24.0, size / 24.0);
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                    g.setColor(color);
                    g.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    draw(g, name);
                } finally {
                    g.dispose();
                }
            }
        };
    }

    private static void draw(Graphics2D g, String name) {
        switch (name) {
            case "grid":
                g.draw(new RoundRectangle2D.Float(3, 3, 7.5f, 7.5f, 2, 2));
                g.draw(new RoundRectangle2D.Float(13.5f, 3, 7.5f, 7.5f, 2, 2));
                g.draw(new RoundRectangle2D.Float(3, 13.5f, 7.5f, 7.5f, 2, 2));
                g.draw(new RoundRectangle2D.Float(13.5f, 13.5f, 7.5f, 7.5f, 2, 2));
                break;
            case "server":
                g.draw(new RoundRectangle2D.Float(3, 3.5f, 18, 7, 2, 2));
                g.draw(new RoundRectangle2D.Float(3, 13.5f, 18, 7, 2, 2));
                g.fill(new Ellipse2D.Float(6.5f, 6, 2, 2));
                g.fill(new Ellipse2D.Float(6.5f, 16, 2, 2));
                g.draw(new Line2D.Float(11, 7, 18, 7));
                g.draw(new Line2D.Float(11, 17, 18, 17));
                break;
            case "network":
                g.draw(new Ellipse2D.Float(3, 3, 7, 7));
                g.draw(new Ellipse2D.Float(14, 3, 7, 7));
                g.draw(new Ellipse2D.Float(8.5f, 15, 7, 7));
                g.draw(new Line2D.Float(9.5f, 8, 15, 16.5f));
                g.draw(new Line2D.Float(14.5f, 8, 9, 16.5f));
                break;
            case "plus":
                g.draw(new Line2D.Float(12, 4.5f, 12, 19.5f));
                g.draw(new Line2D.Float(4.5f, 12, 19.5f, 12));
                break;
            case "trash":
                g.draw(new Line2D.Float(4, 6.5f, 20, 6.5f));
                g.draw(new Path2D.Float() {{
                    moveTo(9, 6.5f); lineTo(9, 4); lineTo(15, 4); lineTo(15, 6.5f);
                }});
                g.draw(new Path2D.Float() {{
                    moveTo(6.2f, 6.5f); lineTo(7.2f, 20); lineTo(16.8f, 20); lineTo(17.8f, 6.5f);
                }});
                g.draw(new Line2D.Float(10, 10, 10, 17));
                g.draw(new Line2D.Float(14, 10, 14, 17));
                break;
            case "search":
                g.draw(new Ellipse2D.Float(4, 4, 12, 12));
                g.draw(new Line2D.Float(15.5f, 15.5f, 20, 20));
                break;
            case "refresh":
                g.draw(new Arc2D.Float(4, 4, 16, 16, 50, 275, Arc2D.OPEN));
                g.draw(new Line2D.Float(17.5f, 2.5f, 17.5f, 8));
                g.draw(new Line2D.Float(17.5f, 8, 12.5f, 8));
                break;
            case "logout":
                g.draw(new Path2D.Float() {{
                    moveTo(15, 4); lineTo(6, 4); curveTo(4.9f, 4, 4, 4.9f, 4, 6);
                    lineTo(4, 18); curveTo(4, 19.1f, 4.9f, 20, 6, 20);
                    lineTo(15, 20);
                }});
                g.draw(new Line2D.Float(10, 12, 20, 12));
                g.draw(new Line2D.Float(16.5f, 8.5f, 20, 12));
                g.draw(new Line2D.Float(16.5f, 15.5f, 20, 12));
                break;
            case "user":
                g.draw(new Ellipse2D.Float(8, 3.5f, 8, 8));
                g.draw(new Path2D.Float() {{
                    moveTo(4, 20.5f);
                    curveTo(4, 16.7f, 7.6f, 14.5f, 12, 14.5f);
                    curveTo(16.4f, 14.5f, 20, 16.7f, 20, 20.5f);
                }});
                break;
            case "lock":
                g.draw(new RoundRectangle2D.Float(4.5f, 10.5f, 15, 10, 2.5f, 2.5f));
                g.draw(new Arc2D.Float(7.5f, 3, 9, 11, 0, 180, Arc2D.OPEN));
                g.draw(new Line2D.Float(7.5f, 8, 7.5f, 10.5f));
                g.draw(new Line2D.Float(16.5f, 8, 16.5f, 10.5f));
                break;
            case "check":
                g.draw(new Path2D.Float() {{ moveTo(4.5f, 12); lineTo(9.5f, 17); lineTo(19.5f, 7); }});
                break;
            case "shield":
                g.draw(new Path2D.Float() {{
                    moveTo(12, 3); lineTo(20, 6); lineTo(20, 12);
                    curveTo(20, 16.2f, 16.4f, 19, 12, 21);
                    curveTo(7.6f, 19, 4, 16.2f, 4, 12);
                    lineTo(4, 6); closePath();
                }});
                g.draw(new Path2D.Float() {{ moveTo(8.5f, 12); lineTo(11, 14.5f); lineTo(15.5f, 9.5f); }});
                break;
            case "alert":
                g.draw(new Path2D.Float() {{
                    moveTo(12, 3.5f); lineTo(21, 20); lineTo(3, 20); closePath();
                }});
                g.draw(new Line2D.Float(12, 9, 12, 14));
                g.fill(new Ellipse2D.Float(11.1f, 16.4f, 1.8f, 1.8f));
                break;
            case "info":
                g.draw(new Ellipse2D.Float(3, 3, 18, 18));
                g.draw(new Line2D.Float(12, 11, 12, 17));
                g.fill(new Ellipse2D.Float(11.1f, 7, 1.8f, 1.8f));
                break;
            case "database":
                g.draw(new Ellipse2D.Float(4, 3.5f, 16, 5.5f));
                g.draw(new Line2D.Float(4, 6.2f, 4, 17.8f));
                g.draw(new Line2D.Float(20, 6.2f, 20, 17.8f));
                g.draw(new Arc2D.Float(4, 15, 16, 5.5f, 180, 180, Arc2D.OPEN));
                g.draw(new Arc2D.Float(4, 9, 16, 5.5f, 180, 180, Arc2D.OPEN));
                break;
            case "arrow-right":
                g.draw(new Line2D.Float(4, 12, 20, 12));
                g.draw(new Line2D.Float(14.5f, 6.5f, 20, 12));
                g.draw(new Line2D.Float(14.5f, 17.5f, 20, 12));
                break;
            default:
                g.draw(new Ellipse2D.Float(5, 5, 14, 14));
                break;
        }
    }

    /** Icon with a soft tinted circle behind it (used by stat cards). */
    public static Icon circle(String name, Color color, int size) {
        Color bg = new Color(color.getRed(), color.getGreen(), color.getBlue(), 28);
        Icon glyph = of(name, color, Math.round(size * 0.52f));
        return new Icon() {
            @Override public int getIconWidth()  { return size; }
            @Override public int getIconHeight() { return size; }
            @Override public void paintIcon(Component c, Graphics g0, int x, int y) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(bg);
                g.fillOval(x, y, size, size);
                int off = (size - glyph.getIconWidth()) / 2;
                glyph.paintIcon(c, g, x + off, y + off);
                g.dispose();
            }
        };
    }

    /** White rounded badge with the brand network glyph (for the login screen). */
    public static ImageIcon logo(int size) {
        Image img = appImage(size, true);
        return new ImageIcon(img);
    }

    /** App / window icon: brand blue rounded square with a white network glyph. */
    public static Image appImage(int size) {
        return appImage(size, false);
    }

    private static Image appImage(int size, boolean white) {
        java.awt.image.BufferedImage img =
                new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int pad = Math.max(1, size / 16);
        int arc = Math.max(6, size / 4);
        if (white) {
            g.setColor(Color.WHITE);
        } else {
            g.setPaint(new GradientPaint(0, 0, new Color(0x3B82F6), size, size, new Color(0x1D4ED8)));
        }
        g.fillRoundRect(pad, pad, size - pad * 2, size - pad * 2, arc, arc);
        Color glyph = white ? Theme.BRAND : Color.WHITE;
        Icon ic = of("network", glyph, Math.round(size * 0.56f));
        int off = (size - ic.getIconWidth()) / 2;
        ic.paintIcon(null, g, off, off);
        g.dispose();
        return img;
    }

    /** Round avatar with a single letter. */
    public static Icon avatar(String letter, Color bg, int size) {
        return new Icon() {
            @Override public int getIconWidth()  { return size; }
            @Override public int getIconHeight() { return size; }
            @Override public void paintIcon(Component c, Graphics g0, int x, int y) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(bg);
                g.fillOval(x, y, size, size);
                g.setColor(Color.WHITE);
                g.setFont(Theme.font(Font.BOLD, Math.max(10, size / 2 - 1)));
                FontMetrics fm = g.getFontMetrics();
                int tx = x + (size - fm.stringWidth(letter)) / 2;
                int ty = y + (size - fm.getHeight()) / 2 + fm.getAscent();
                g.drawString(letter, tx, ty);
                g.dispose();
            }
        };
    }
}
