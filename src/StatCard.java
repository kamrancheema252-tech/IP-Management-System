/*
 * IP Management System (IPMS)
 * Author : Kamran Ilyas
 * Project: Semester project - December 2026
 * License: MIT
 */
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Dashboard statistic card: tinted icon + title + big value + hint. */
public class StatCard extends RoundedPanel {

    private final JLabel valueLabel;

    public StatCard(String title, String iconName, Color accent, String hint) {
        super(14);
        setLayout(new BorderLayout(13, 0));
        setBorder(new EmptyBorder(15, 16, 15, 16));

        JLabel icon = new JLabel(Icons.circle(iconName, accent, 40));
        icon.setVerticalAlignment(SwingConstants.TOP);
        add(icon, BorderLayout.WEST);

        JPanel texts = Theme.transparent(new GridLayout(3, 1, 0, 0));
        JLabel titleLabel = Theme.label(title, 11, Font.PLAIN, Theme.TEXT_MUTED);
        valueLabel = Theme.label("--", 23, Font.BOLD, Theme.TEXT);
        JLabel hintLabel = Theme.label(hint, 10, Font.PLAIN, Theme.TEXT_FAINT);
        texts.add(titleLabel);
        texts.add(valueLabel);
        texts.add(hintLabel);
        add(texts, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}
