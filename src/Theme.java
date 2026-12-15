/*
 * IP Management System (IPMS)
 * Author : Kamran Ilyas
 * Project: Semester project - December 2026
 * License: MIT
 */
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Central design system for the application.
 * All colors, fonts and reusable widgets live here so the whole
 * application looks consistent.
 */
public final class Theme {

    /* ---------- Brand palette ---------- */
    public static final Color BRAND          = new Color(0x2563EB);
    public static final Color BRAND_HOVER    = new Color(0x1D4ED8);
    public static final Color BRAND_PRESSED  = new Color(0x1E40AF);
    public static final Color BRAND_SOFT     = new Color(0xDBEAFE);

    public static final Color SIDEBAR        = new Color(0x0F172A);
    public static final Color SIDEBAR_CARD   = new Color(0x16213B);
    public static final Color SIDEBAR_HOVER  = new Color(0x1E2B47);
    public static final Color SIDEBAR_TEXT   = new Color(0x94A3B8);
    public static final Color SIDEBAR_FAINT  = new Color(0x64748B);

    public static final Color BG             = new Color(0xF1F5F9);
    public static final Color CARD           = Color.WHITE;
    public static final Color CARD_ALT       = new Color(0xF8FAFC);
    public static final Color BORDER         = new Color(0xE2E8F0);
    public static final Color BORDER_SOFT    = new Color(0xEEF2F7);

    public static final Color TEXT           = new Color(0x0F172A);
    public static final Color TEXT_MUTED     = new Color(0x64748B);
    public static final Color TEXT_FAINT     = new Color(0x94A3B8);

    public static final Color SUCCESS        = new Color(0x059669);
    public static final Color SUCCESS_BG     = new Color(0xD1FAE5);
    public static final Color DANGER         = new Color(0xDC2626);
    public static final Color DANGER_BG      = new Color(0xFEE2E2);
    public static final Color WARNING        = new Color(0xD97706);
    public static final Color WARNING_BG     = new Color(0xFEF3C7);
    public static final Color INFO           = new Color(0x0284C7);
    public static final Color INFO_BG        = new Color(0xE0F2FE);

    public static final String FONT_FAMILY = pickFont();

    private static boolean applied = false;

    private Theme() {}

    /* ---------- Fonts ---------- */

    private static String pickFont() {
        Font f = new Font("Segoe UI", Font.PLAIN, 13);
        if ("Segoe UI".equalsIgnoreCase(f.getFamily())) {
            return "Segoe UI";
        }
        return "SansSerif";
    }

    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    public static JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    /* ---------- Look and feel ---------- */

    public static synchronized void apply() {
        if (applied) {
            return;
        }
        applied = true;

        FlatLightLaf.setup();

        UIManager.put("defaultFont", font(Font.PLAIN, 13));

        UIManager.put("Component.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Component.focusColor", new Color(0x93C5FD));
        UIManager.put("Component.borderColor", BORDER);
        UIManager.put("Component.disabledBorderColor", BORDER);

        UIManager.put("Button.arc", 10);
        UIManager.put("Button.margin", new Insets(9, 16, 9, 16));
        UIManager.put("Button.default.boldText", true);
        UIManager.put("Button.default.arc", 10);
        UIManager.put("Button.default.background", BRAND);
        UIManager.put("Button.default.foreground", Color.WHITE);
        UIManager.put("Button.default.hoverBackground", BRAND_HOVER);
        UIManager.put("Button.default.pressedBackground", BRAND_PRESSED);
        UIManager.put("Button.default.borderColor", BRAND);
        UIManager.put("Button.default.focusWidth", 0);
        UIManager.put("Button.default.innerFocusWidth", 0);

        UIManager.put("TextComponent.arc", 10);
        UIManager.put("TextComponent.selectAllOnFocus", false);
        UIManager.put("TextField.placeholderForeground", TEXT_FAINT);
        UIManager.put("PasswordField.showRevealButton", true);

        UIManager.put("ComboBox.arc", 10);
        UIManager.put("ComboBox.background", CARD);
        UIManager.put("ComboBox.selectionBackground", new Color(0xEFF6FF));
        UIManager.put("ComboBox.selectionForeground", TEXT);

        UIManager.put("Panel.background", BG);

        UIManager.put("Table.background", CARD);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.showHorizontalLines", false);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        UIManager.put("Table.selectionBackground", new Color(0xEFF6FF));
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.selectionInactiveBackground", new Color(0xEFF6FF));
        UIManager.put("Table.selectionInactiveForeground", TEXT);

        UIManager.put("TableHeader.background", CARD);
        UIManager.put("TableHeader.foreground", TEXT_MUTED);
        UIManager.put("TableHeader.separatorColor", BORDER);
        UIManager.put("TableHeader.bottomSeparatorColor", BORDER);
        UIManager.put("TableHeader.cellBorder", new EmptyBorder(0, 16, 0, 16));
        UIManager.put("TableHeader.height", 42);
        UIManager.put("TableHeader.font", font(Font.BOLD, 11));

        UIManager.put("ScrollBar.width", 11);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.trackArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.track", BG);
        UIManager.put("ScrollBar.thumb", new Color(0xCBD5E1));
        UIManager.put("ScrollBar.hoverThumbColor", new Color(0x94A3B8));
        UIManager.put("ScrollBar.showButtons", false);

        UIManager.put("ToolTip.background", SIDEBAR);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", new EmptyBorder(6, 9, 6, 9));

        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);

        UIManager.put("Spinner.arc", 10);
    }

    /* ---------- Buttons ---------- */

    public enum Kind { PRIMARY, SECONDARY, DANGER, GHOST }

    public static JButton button(String text, String iconName, Kind kind) {
        JButton b = new JButton(text);
        b.setFont(font(Font.PLAIN, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setIconTextGap(8);
        b.setFocusPainted(false);
        b.setAlignmentY(Component.CENTER_ALIGNMENT);

        Color iconColor;
        String style;

        switch (kind) {
            case PRIMARY:
                style = "arc:10; borderWidth:0; focusWidth:0; innerFocusWidth:0;"
                        + "background:#2563EB; foreground:#FFFFFF;"
                        + "hoverBackground:#1D4ED8; pressedBackground:#1E40AF;"
                        + "disabledBackground:#BFDBFE; disabledText:#EFF6FF;";
                iconColor = Color.WHITE;
                break;
            case DANGER:
                style = "arc:10; borderWidth:0; focusWidth:0; innerFocusWidth:0;"
                        + "background:#FEE2E2; foreground:#DC2626;"
                        + "hoverBackground:#FECACA; pressedBackground:#FCA5A5;"
                        + "disabledBackground:#F8FAFC; disabledText:#CBD5E1;";
                iconColor = DANGER;
                break;
            case GHOST:
                style = "arc:10; borderWidth:0; focusWidth:0; innerFocusWidth:0;"
                        + "background:#FFFFFF; foreground:#475569;"
                        + "hoverBackground:#F1F5F9; pressedBackground:#E2E8F0;"
                        + "disabledBackground:#FFFFFF; disabledText:#CBD5E1;";
                iconColor = new Color(0x475569);
                break;
            default:
                style = "arc:10; borderWidth:1; borderColor:#E2E8F0; focusWidth:0; innerFocusWidth:0;"
                        + "background:#FFFFFF; foreground:#334155;"
                        + "hoverBackground:#F8FAFC; pressedBackground:#F1F5F9;"
                        + "disabledBackground:#FFFFFF; disabledText:#CBD5E1;";
                iconColor = new Color(0x475569);
                break;
        }

        b.putClientProperty(FlatClientProperties.STYLE, style);
        if (iconName != null) {
            b.setIcon(Icons.of(iconName, b.isEnabled() ? iconColor : new Color(0xCBD5E1), 17));
            b.putClientProperty("icon.color", iconColor);
        }
        b.setBorder(new EmptyBorder(9, 16, 9, 16));
        return b;
    }

    public static JButton iconButton(String iconName, String tooltip) {
        JButton b = new JButton();
        b.setToolTipText(tooltip);
        b.setFont(font(Font.PLAIN, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFocusPainted(false);
        b.setAlignmentY(Component.CENTER_ALIGNMENT);
        b.putClientProperty(FlatClientProperties.STYLE,
                "arc:10; borderWidth:1; borderColor:#E2E8F0; focusWidth:0; innerFocusWidth:0;"
                        + "background:#FFFFFF; foreground:#475569;"
                        + "hoverBackground:#F8FAFC; pressedBackground:#F1F5F9;"
                        + "disabledBackground:#FFFFFF; disabledText:#CBD5E1;");
        b.setIcon(Icons.of(iconName, new Color(0x475569), 18));
        b.setBorder(new EmptyBorder(9, 9, 9, 9));
        b.setPreferredSize(new Dimension(40, 40));
        b.setMaximumSize(new Dimension(40, 40));
        b.setMinimumSize(new Dimension(40, 40));
        return b;
    }

    /* ---------- Text fields ---------- */

    public static JTextField field(String placeholder, String leadingIcon) {
        JTextField f = new JTextField();
        styleField(f, placeholder, leadingIcon);
        f.setFont(font(Font.PLAIN, 14));
        f.setForeground(TEXT);
        return f;
    }

    public static JPasswordField passwordField(String placeholder, String leadingIcon) {
        JPasswordField f = new JPasswordField();
        styleField(f, placeholder, leadingIcon);
        f.setFont(font(Font.PLAIN, 14));
        f.setForeground(TEXT);
        return f;
    }

    private static void styleField(JTextField f, String placeholder, String leadingIcon) {
        f.setPreferredSize(new Dimension(220, 42));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        f.setMinimumSize(new Dimension(120, 42));
        f.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        if (leadingIcon != null) {
            f.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON,
                    Icons.of(leadingIcon, TEXT_FAINT, 16));
        }
    }

    /* ---------- Layout helpers ---------- */

    public static JPanel transparent(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    public static void stretch(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension pref = c.getPreferredSize();
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, pref.height));
    }

    public static void gap(JPanel box, int height) {
        box.add(Box.createVerticalStrut(height));
    }

    public static RoundedPanel card() {
        RoundedPanel p = new RoundedPanel(16);
        p.setLayout(new BorderLayout());
        return p;
    }
}
