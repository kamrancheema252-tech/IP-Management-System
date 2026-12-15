/*
 * IP Management System (IPMS)
 * Author : Kamran Ilyas
 * Project: Semester project - December 2026
 * License: MIT
 */
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

/**
 * Modern login screen.
 * Database authentication logic is unchanged from the working version.
 */
public class LoginDialog extends JDialog {

    private JTextField txtUser;
    private JPasswordField txtPass;
    private JLabel lblError;
    private JButton btnLogin;
    private boolean authenticated = false;

    public LoginDialog(Frame parent) {
        super(parent, "IP Manager - Login", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        setIconImage(Icons.appImage(64));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CARD);
        root.add(buildBrandPanel(), BorderLayout.WEST);
        root.add(buildFormPanel(), BorderLayout.CENTER);
        setContentPane(root);

        pack();
        setSize(880, 520);
        setLocationRelativeTo(parent);

        getRootPane().setDefaultButton(btnLogin);
        getRootPane().registerKeyboardAction(
                e -> {
                    authenticated = false;
                    dispose();
                },
                KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        SwingUtilities.invokeLater(() -> txtPass.requestFocusInWindow());
    }

    /* ------------------------------------------------------------------ */
    /*  Left brand panel                                                    */
    /* ------------------------------------------------------------------ */

    private JPanel buildBrandPanel() {
        JPanel brand = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(
                        0, 0, new Color(0x1E3A8A),
                        getWidth(), getHeight(), new Color(0x3B82F6)));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(255, 255, 255, 16));
                g2.fillOval(-90, -80, 280, 280);
                g2.setColor(new Color(255, 255, 255, 10));
                g2.fillOval(getWidth() - 150, getHeight() - 170, 300, 300);
                g2.setColor(new Color(255, 255, 255, 12));
                g2.drawOval(getWidth() - 90, 70, 180, 180);
                g2.dispose();
            }
        };
        brand.setPreferredSize(new Dimension(360, 0));
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(38, 38, 34, 38));

        JPanel logoRow = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel logo = new JLabel(Icons.logo(40));
        logoRow.add(logo);
        logoRow.add(Box.createHorizontalStrut(12));

        JPanel logoText = Theme.transparent(new GridLayout(2, 1));
        logoText.add(Theme.label("IP Manager", 17, Font.BOLD, Color.WHITE));
        logoText.add(Theme.label("Network Console", 10, Font.PLAIN, new Color(255, 255, 255, 150)));
        logoRow.add(logoText);
        brand.add(logoRow);

        brand.add(Box.createVerticalStrut(48));
        brand.add(Theme.label("Complete control of", 27, Font.BOLD, Color.WHITE));
        brand.add(Box.createVerticalStrut(2));
        brand.add(Theme.label("your network.", 27, Font.BOLD, Color.WHITE));

        brand.add(Box.createVerticalStrut(16));
        JLabel sub = new JLabel("<html>Assign IP addresses, find free IPs<br>and keep every record safely<br>in MySQL.</html>");
        sub.setFont(Theme.font(Font.PLAIN, 12));
        sub.setForeground(new Color(255, 255, 255, 185));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(sub);

        brand.add(Box.createVerticalStrut(30));
        brand.add(featureRow("Duplicate IP check"));
        brand.add(Box.createVerticalStrut(12));
        brand.add(featureRow("Instant search"));
        brand.add(Box.createVerticalStrut(12));
        brand.add(featureRow("MySQL backed storage"));

        brand.add(Box.createVerticalGlue());
        JLabel footer = Theme.label("Computer Networks  â€¢  Semester Project", 10, Font.PLAIN,
                new Color(255, 255, 255, 130));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(footer);

        return brand;
    }

    private JPanel featureRow(String text) {
        JPanel row = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel check = new JLabel(Icons.of("check", Color.WHITE, 13));
        check.setBorder(new EmptyBorder(2, 0, 0, 9));
        row.add(check);

        JLabel label = Theme.label(text, 12, Font.PLAIN, new Color(255, 255, 255, 210));
        row.add(label);
        return row;
    }

    /* ------------------------------------------------------------------ */
    /*  Right form panel                                                    */
    /* ------------------------------------------------------------------ */

    private JPanel buildFormPanel() {
        JPanel form = new JPanel();
        form.setBackground(Theme.CARD);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(44, 52, 34, 52));

        JLabel title = Theme.label("Welcome back", 26, Font.BOLD, Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(title);

        form.add(Box.createVerticalStrut(6));
        JLabel subtitle = Theme.label("Sign in to continue to your network dashboard", 12,
                Font.PLAIN, Theme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(subtitle);

        form.add(Box.createVerticalStrut(26));

        JLabel userLabel = Theme.label("Username", 11, Font.BOLD, Theme.TEXT);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(userLabel);
        form.add(Box.createVerticalStrut(7));

        txtUser = Theme.field("Enter username", "user");
        txtUser.setText("admin");
        Theme.stretch(txtUser);
        form.add(txtUser);

        form.add(Box.createVerticalStrut(15));

        JLabel passLabel = Theme.label("Password", 11, Font.BOLD, Theme.TEXT);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(passLabel);
        form.add(Box.createVerticalStrut(7));

        txtPass = Theme.passwordField("Enter password", "lock");
        Theme.stretch(txtPass);
        form.add(txtPass);

        form.add(Box.createVerticalStrut(6));

        lblError = new JLabel(" ");
        lblError.setFont(Theme.font(Font.PLAIN, 12));
        lblError.setForeground(Theme.DANGER);
        lblError.setIconTextGap(6);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblError.setPreferredSize(new Dimension(10, 20));
        lblError.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        lblError.setVisible(false);
        form.add(lblError);

        form.add(Box.createVerticalStrut(8));

        btnLogin = Theme.button("Sign In", "arrow-right", Theme.Kind.PRIMARY);
        btnLogin.setFont(Theme.font(Font.BOLD, 13));
        btnLogin.setIconTextGap(10);
        btnLogin.setPreferredSize(new Dimension(220, 44));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> checkLogin());
        form.add(btnLogin);

        form.add(Box.createVerticalStrut(18));

        JPanel hint = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lock = new JLabel(Icons.of("shield", Theme.TEXT_FAINT, 14));
        lock.setBorder(new EmptyBorder(0, 0, 0, 7));
        hint.add(lock);
        hint.add(Theme.label("Authorized access only", 11, Font.PLAIN, Theme.TEXT_FAINT));
        form.add(hint);

        form.add(Box.createVerticalGlue());

        JLabel version = Theme.label("IP Manager  v2.0   â€¢   MySQL 8", 10, Font.PLAIN, Theme.TEXT_FAINT);
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(version);

        return form;
    }

    /* ------------------------------------------------------------------ */
    /*  Login logic (same as the working version)                           */
    /* ------------------------------------------------------------------ */

    private void checkLogin() {
        String username = txtUser.getText().trim();
        String password = new String(txtPass.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        setBusy(true);
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return authenticate(username, password);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        authenticated = true;
                        dispose();
                    } else {
                        showError("Incorrect username or password.");
                        txtPass.setText("");
                        txtPass.requestFocusInWindow();
                    }
                } catch (Exception ex) {
                    showError("Database Error: " + ex.getMessage());
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    private boolean authenticate(String username, String password) {
        boolean valid = false;
        try (Connection con = Database.getConnection()) {
            // Keep the original behaviour: make sure the default account exists.
            try (Statement st = con.createStatement()) {
                st.executeUpdate("CREATE TABLE IF NOT EXISTS users (id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "username VARCHAR(50) UNIQUE, password VARCHAR(50))");
                st.executeUpdate("INSERT INTO users (username, password) VALUES ('admin', '123123') "
                        + "ON DUPLICATE KEY UPDATE password='123123'");
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM users WHERE username=? AND password=?")) {
                ps.setString(1, username);
                ps.setString(2, password);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        valid = true;
                    }
                }
            }
        } catch (Exception ex) {
            // Same offline fallback as the original application.
            if (username.equalsIgnoreCase("admin") && password.equals("123123")) {
                valid = true;
            }
        }
        return valid;
    }

    private void setBusy(boolean busy) {
        btnLogin.setEnabled(!busy);
        btnLogin.setText(busy ? "Signing in..." : "Sign In");
        txtUser.setEnabled(!busy);
        txtPass.setEnabled(!busy);
        setCursor(busy
                ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
                : Cursor.getDefaultCursor());
    }

    private void showError(String message) {
        lblError.setText(message);
        lblError.setIcon(Icons.of("alert", Theme.DANGER, 14));
        lblError.setVisible(true);
        revalidate();
        repaint();
    }

    public static boolean showLogin() {
        LoginDialog dlg = new LoginDialog(null);
        dlg.setVisible(true);
        return dlg.authenticated;
    }
}
