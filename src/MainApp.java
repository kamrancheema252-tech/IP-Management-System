/*
 * IP Management System (IPMS)
 * Author : Kamran Ilyas
 * Project: Semester project - December 2026
 * License: MIT
 */
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Main dashboard.
 * All database operations (add / delete / search / load) are the same as the
 * original working version. Only the presentation layer was redesigned.
 */
public class MainApp extends JFrame {

    private JTextField txtName, txtIP, txtSearch;
    private DefaultTableModel model;
    private JTable table;
    private JButton btnDelete, btnAdd;
    private StatCard cardTotal, cardAssigned, cardFree, cardUtil;
    private JLabel lblTitle, lblSubtitle, lblFooter, lblUpdated, dbDot, dbText;
    private JPanel tableArea;
    private CardLayout tableCards;
    private Timer searchTimer;
    private NavButton navDashboard;

    public MainApp() {
        setTitle("IP Manager - Network Administration");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int winW = Math.min(1200, Math.max(1000, screen.width - 80));
        int winH = Math.min(740, Math.max(600, screen.height - 110));
        setSize(winW, winH);
        setMinimumSize(new Dimension(Math.min(1000, winW), Math.min(640, winH)));
        setLocationRelativeTo(null);
        setIconImage(Icons.appImage(64));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(Theme.BG);
        content.setBorder(new EmptyBorder(22, 26, 14, 26));
        content.add(buildHeader(), BorderLayout.NORTH);

        JPanel body = Theme.transparent(new BorderLayout(0, 16));
        body.add(buildStats(), BorderLayout.NORTH);
        body.add(buildTableCard(), BorderLayout.CENTER);
        content.add(body, BorderLayout.CENTER);

        root.add(content, BorderLayout.CENTER);

        installShortcuts();
        loadAll();
    }

    /* ------------------------------------------------------------------ */
    /*  Sidebar                                                             */
    /* ------------------------------------------------------------------ */

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(238, 0));
        side.setBorder(new EmptyBorder(20, 14, 16, 14));

        JPanel top = Theme.transparent(null);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel brand = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel logo = new JLabel(Icons.logo(34));
        brand.add(logo);
        brand.add(Box.createHorizontalStrut(11));
        JPanel brandText = Theme.transparent(new GridLayout(2, 1, 0, 0));
        brandText.add(Theme.label("IP Manager", 16, Font.BOLD, Color.WHITE));
        brandText.add(Theme.label("Network Console", 9, Font.PLAIN, Theme.SIDEBAR_FAINT));
        brand.add(brandText);
        top.add(brand);

        top.add(Box.createVerticalStrut(30));
        top.add(sectionLabel("NAVIGATION"));
        top.add(Box.createVerticalStrut(2));

        navDashboard = new NavButton("Dashboard", "grid", () -> loadAll());
        navDashboard.setActive(true);
        top.add(navDashboard);

        top.add(Box.createVerticalStrut(22));
        top.add(sectionLabel("QUICK ACTIONS"));
        top.add(Box.createVerticalStrut(2));
        top.add(new NavButton("Add Record", "plus", () -> txtName.requestFocusInWindow()));
        top.add(new NavButton("Search", "search", () -> txtSearch.requestFocusInWindow()));
        top.add(new NavButton("Refresh", "refresh", this::loadAll));

        side.add(top, BorderLayout.NORTH);

        JPanel bottom = Theme.transparent(null);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        RoundedPanel dbChip = new RoundedPanel(9, Theme.SIDEBAR_CARD, null);
        dbChip.setLayout(new FlowLayout(FlowLayout.LEFT, 9, 6));
        dbChip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        dbChip.setAlignmentX(Component.LEFT_ALIGNMENT);
        dbDot = new JLabel("\u25CF");
        dbDot.setFont(Theme.font(Font.PLAIN, 9));
        dbDot.setForeground(Theme.SUCCESS);
        dbText = Theme.label("MySQL Connected", 10, Font.PLAIN, Theme.SIDEBAR_TEXT);
        dbChip.add(dbDot);
        dbChip.add(dbText);
        bottom.add(dbChip);

        bottom.add(Box.createVerticalStrut(9));

        RoundedPanel userCard = new RoundedPanel(11, Theme.SIDEBAR_CARD, null);
        userCard.setLayout(new BorderLayout(9, 0));
        userCard.setBorder(new EmptyBorder(9, 10, 9, 7));
        userCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        userCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel avatar = new JLabel(Icons.avatar("A", Theme.BRAND, 32));
        JPanel userText = Theme.transparent(new GridLayout(2, 1, 0, 0));
        userText.add(Theme.label("Administrator", 12, Font.BOLD, Color.WHITE));
        userText.add(Theme.label("admin", 9, Font.PLAIN, Theme.SIDEBAR_TEXT));

        JButton logout = new JButton(Icons.of("logout", Theme.SIDEBAR_TEXT, 16));
        logout.setToolTipText("Logout");
        logout.setBorder(new EmptyBorder(6, 6, 6, 6));
        logout.setContentAreaFilled(false);
        logout.setFocusPainted(false);
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> doLogout());

        userCard.add(avatar, BorderLayout.WEST);
        userCard.add(userText, BorderLayout.CENTER);
        userCard.add(logout, BorderLayout.EAST);
        bottom.add(userCard);

        side.add(bottom, BorderLayout.SOUTH);
        return side;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = Theme.label(text, 9, Font.BOLD, new Color(0x475569));
        l.setBorder(new EmptyBorder(0, 12, 7, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    /** Sidebar navigation item with a subtle active / hover background. */
    private static class NavButton extends JButton {
        private final String iconName;
        private boolean active;
        private boolean hover;

        NavButton(String text, String iconName, Runnable action) {
            super(text);
            this.iconName = iconName;

            setFont(Theme.font(Font.PLAIN, 13));
            setForeground(Theme.SIDEBAR_TEXT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setIcon(Icons.of(iconName, Theme.SIDEBAR_TEXT, 17));
            setIconTextGap(11);
            setBorder(new EmptyBorder(10, 12, 10, 12));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(200, 40));

            addActionListener(e -> action.run());
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : Theme.SIDEBAR_TEXT);
            setIcon(Icons.of(iconName, active ? Color.WHITE : Theme.SIDEBAR_TEXT, 17));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(Theme.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
            } else if (hover) {
                g2.setColor(Theme.SIDEBAR_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /* ------------------------------------------------------------------ */
    /*  Top header                                                          */
    /* ------------------------------------------------------------------ */

    private JPanel buildHeader() {
        JPanel header = Theme.transparent(new BorderLayout(18, 0));

        JPanel titles = Theme.transparent(null);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        lblTitle = Theme.label("Dashboard", 23, Font.BOLD, Theme.TEXT);
        lblSubtitle = Theme.label("Manage all IP addresses on your network from one place",
                12, Font.PLAIN, Theme.TEXT_MUTED);
        titles.add(lblTitle);
        titles.add(Box.createVerticalStrut(3));
        titles.add(lblSubtitle);
        header.add(titles, BorderLayout.WEST);

        JPanel right = Theme.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        txtSearch = Theme.field("Search name or IP...", "search");
        txtSearch.setPreferredSize(new Dimension(285, 40));
        txtSearch.setMaximumSize(new Dimension(285, 40));
        txtSearch.setMinimumSize(new Dimension(285, 40));

        searchTimer = new Timer(260, e -> search(txtSearch.getText().trim()));
        searchTimer.setRepeats(false);
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { searchTimer.restart(); }
            @Override public void removeUpdate(DocumentEvent e)  { searchTimer.restart(); }
            @Override public void changedUpdate(DocumentEvent e) { searchTimer.restart(); }
        });
        txtSearch.addActionListener(e -> {
            searchTimer.stop();
            search(txtSearch.getText().trim());
        });

        JButton refresh = Theme.iconButton("refresh", "Refresh (F5)");
        refresh.addActionListener(e -> loadAll());

        right.add(txtSearch);
        right.add(refresh);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    /* ------------------------------------------------------------------ */
    /*  Statistics                                                          */
    /* ------------------------------------------------------------------ */

    private JPanel buildStats() {
        JPanel stats = Theme.transparent(new GridLayout(1, 4, 14, 0));
        stats.setPreferredSize(new Dimension(0, 104));

        cardTotal = new StatCard("Total IPs", "network", Theme.BRAND, "In database");
        cardAssigned = new StatCard("Assigned", "check", Theme.SUCCESS, "Currently in use");
        cardFree = new StatCard("Free", "server", Theme.INFO, "Available addresses");
        cardUtil = new StatCard("Utilization", "shield", Theme.WARNING, "IPs in use");

        stats.add(cardTotal);
        stats.add(cardAssigned);
        stats.add(cardFree);
        stats.add(cardUtil);
        return stats;
    }

    /* ------------------------------------------------------------------ */
    /*  Table card                                                          */
    /* ------------------------------------------------------------------ */

    private JPanel buildTableCard() {
        RoundedPanel card = new RoundedPanel(16);
        card.setLayout(new BorderLayout());

        JPanel headWrap = Theme.transparent(null);
        headWrap.setLayout(new BoxLayout(headWrap, BoxLayout.Y_AXIS));

        JPanel head = Theme.transparent(new BorderLayout());
        head.setBorder(new EmptyBorder(18, 20, 12, 20));

        JPanel headTitles = Theme.transparent(null);
        headTitles.setLayout(new BoxLayout(headTitles, BoxLayout.Y_AXIS));
        headTitles.add(Theme.label("IP Address Records", 15, Font.BOLD, Theme.TEXT));
        headTitles.add(Box.createVerticalStrut(2));
        headTitles.add(Theme.label("All assigned and free IP addresses", 11, Font.PLAIN, Theme.TEXT_MUTED));
        head.add(headTitles, BorderLayout.WEST);

        JPanel headActions = Theme.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnDelete = Theme.button("Delete", "trash", Theme.Kind.DANGER);
        btnDelete.setEnabled(false);
        btnDelete.addActionListener(e -> deleteRecord());

        JButton showAll = Theme.button("Show All", "grid", Theme.Kind.SECONDARY);
        showAll.addActionListener(e -> {
            txtSearch.setText("");
            loadAll();
        });

        headActions.add(btnDelete);
        headActions.add(showAll);
        head.add(headActions, BorderLayout.EAST);
        headWrap.add(head);

        headWrap.add(buildQuickAdd());
        card.add(headWrap, BorderLayout.NORTH);

        buildTable();
        tableCards = new CardLayout();
        tableArea = new JPanel(tableCards);
        tableArea.setOpaque(false);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(0, 8, 0, 8));
        scroll.getViewport().setBackground(Theme.CARD);
        scroll.setBackground(Theme.CARD);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getHorizontalScrollBar().setUnitIncrement(18);

        tableArea.add(scroll, "table");
        tableArea.add(buildEmptyState(), "empty");
        card.add(tableArea, BorderLayout.CENTER);

        JPanel foot = Theme.transparent(new BorderLayout());
        foot.setBorder(new MatteBorder(1, 0, 0, 0, Theme.BORDER_SOFT));
        JPanel footInner = Theme.transparent(new BorderLayout());
        footInner.setBorder(new EmptyBorder(10, 20, 10, 20));
        lblFooter = Theme.label("0 records", 11, Font.PLAIN, Theme.TEXT_MUTED);
        lblUpdated = Theme.label("", 11, Font.PLAIN, Theme.TEXT_FAINT);
        footInner.add(lblFooter, BorderLayout.WEST);
        footInner.add(lblUpdated, BorderLayout.EAST);
        foot.add(footInner, BorderLayout.CENTER);
        card.add(foot, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildQuickAdd() {
        JPanel wrap = Theme.transparent(new BorderLayout());
        wrap.setBorder(new EmptyBorder(0, 20, 15, 20));

        RoundedPanel quick = new RoundedPanel(12, Theme.CARD_ALT, Theme.BORDER_SOFT);
        quick.setLayout(new BorderLayout(10, 0));
        quick.setBorder(new EmptyBorder(9, 12, 9, 10));

        JLabel quickLabel = Theme.label("Quick add", 11, Font.BOLD, Theme.TEXT_MUTED);
        quickLabel.setBorder(new EmptyBorder(0, 2, 0, 8));
        quick.add(quickLabel, BorderLayout.WEST);

        txtName = Theme.field("Computer name", "server");
        txtName.setPreferredSize(new Dimension(220, 38));
        txtName.setMaximumSize(new Dimension(220, 38));
        txtName.setMinimumSize(new Dimension(180, 38));

        txtIP = Theme.field("IP address  e.g. 192.168.1.10", "network");
        txtIP.setPreferredSize(new Dimension(240, 38));
        txtIP.setMaximumSize(new Dimension(240, 38));
        txtIP.setMinimumSize(new Dimension(200, 38));

        JPanel fields = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        fields.add(txtName);
        fields.add(txtIP);
        quick.add(fields, BorderLayout.CENTER);

        btnAdd = Theme.button("Add Record", "plus", Theme.Kind.PRIMARY);
        btnAdd.addActionListener(e -> addRecord());
        quick.add(btnAdd, BorderLayout.EAST);

        txtIP.addActionListener(e -> addRecord());

        wrap.add(quick, BorderLayout.CENTER);
        return wrap;
    }

    private void buildTable() {
        model = new DefaultTableModel(
                new String[]{"ID", "Computer Name", "IP Address", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setFont(Theme.font(Font.PLAIN, 13));
        table.setRowHeight(44);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(false);
        table.setFocusable(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));

        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(
                        t, value, selected, focused, row, column);
                l.setFont(Theme.font(Font.BOLD, 11));
                l.setForeground(Theme.TEXT_MUTED);
                l.setBackground(Theme.CARD);
                l.setHorizontalAlignment(SwingConstants.LEFT);
                l.setBorder(new EmptyBorder(0, 16, 0, 16));
                return l;
            }
        });

        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(330);
        table.getColumnModel().getColumn(2).setPreferredWidth(190);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);

        table.getColumnModel().getColumn(0).setCellRenderer(new CellRenderer(true, false));
        table.getColumnModel().getColumn(1).setCellRenderer(new CellRenderer(false, false));
        table.getColumnModel().getColumn(2).setCellRenderer(new CellRenderer(false, true));
        table.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer());

        table.getSelectionModel().addListSelectionListener(e -> updateDeleteButton());
    }

    private JPanel buildEmptyState() {
        JPanel empty = Theme.transparent(new GridBagLayout());

        JPanel inner = Theme.transparent(null);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel icon = new JLabel(Icons.of("network", new Color(0xCBD5E1), 52));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel title = Theme.label("No records found", 16, Font.BOLD, Theme.TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub = Theme.label("Use Quick add to create your first IP record.",
                12, Font.PLAIN, Theme.TEXT_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        inner.add(icon);
        inner.add(Box.createVerticalStrut(12));
        inner.add(title);
        inner.add(Box.createVerticalStrut(5));
        inner.add(sub);
        inner.add(Box.createVerticalStrut(16));

        JButton add = Theme.button("Add New Record", "plus", Theme.Kind.PRIMARY);
        add.setAlignmentX(Component.CENTER_ALIGNMENT);
        add.addActionListener(e -> txtName.requestFocusInWindow());
        inner.add(add);

        empty.add(inner);
        return empty;
    }

    /* ------------------------------------------------------------------ */
    /*  Table renderers                                                     */
    /* ------------------------------------------------------------------ */

    private static class CellRenderer extends DefaultTableCellRenderer {
        private final boolean muted;
        private final boolean mono;

        CellRenderer(boolean muted, boolean mono) {
            this.muted = muted;
            this.mono = mono;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            setBorder(new EmptyBorder(0, 16, 0, 16));
            setFont(mono
                    ? new Font("Consolas", Font.PLAIN, 12)
                    : Theme.font(muted ? Font.PLAIN : Font.PLAIN, 13));

            if (selected) {
                setBackground(new Color(0xEFF6FF));
                setForeground(Theme.TEXT);
            } else {
                setBackground(row % 2 == 0 ? Theme.CARD : Theme.CARD_ALT);
                setForeground(muted ? Theme.TEXT_FAINT : Theme.TEXT);
            }
            return this;
        }
    }

    private static class StatusRenderer extends JPanel implements TableCellRenderer {
        private final Pill pill = new Pill();

        StatusRenderer() {
            setOpaque(true);
            setLayout(new GridBagLayout());
            setBorder(new EmptyBorder(0, 14, 0, 14));
            add(pill);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            String status = value == null ? "" : value.toString();
            Color fg = Theme.SUCCESS;
            Color bg = Theme.SUCCESS_BG;

            if (status.equalsIgnoreCase("Free")) {
                fg = Theme.INFO;
                bg = Theme.INFO_BG;
            } else if (status.equalsIgnoreCase("Reserved")) {
                fg = Theme.WARNING;
                bg = Theme.WARNING_BG;
            } else if (!status.equalsIgnoreCase("Assigned")) {
                fg = Theme.TEXT_MUTED;
                bg = new Color(0xF1F5F9);
            }

            pill.setText(status);
            pill.setForeground(fg);
            pill.setBackgroundTint(bg);
            setBackground(selected ? new Color(0xEFF6FF)
                    : (row % 2 == 0 ? Theme.CARD : Theme.CARD_ALT));
            return this;
        }
    }

    private static class Pill extends JLabel {
        private Color tint = Theme.SUCCESS_BG;

        Pill() {
            setOpaque(false);
            setFont(Theme.font(Font.BOLD, 10));
            setBorder(new EmptyBorder(4, 10, 4, 10));
        }

        void setBackgroundTint(Color c) {
            this.tint = c;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(tint);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 999, 999);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /* ------------------------------------------------------------------ */
    /*  Data operations (logic unchanged)                                   */
    /* ------------------------------------------------------------------ */

    void addRecord() {
        String name = txtName.getText().trim();
        String ip = txtIP.getText().trim();

        if (name.isEmpty() || ip.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both Computer Name and IP address.",
                    "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection con = Database.getConnection()) {
            // Duplicate check
            try (PreparedStatement chk = con.prepareStatement(
                    "SELECT id FROM records WHERE ip_address=?")) {
                chk.setString(1, ip);
                if (chk.executeQuery().next()) {
                    JOptionPane.showMessageDialog(this,
                            "This IP address already exists in the system.",
                            "Duplicate IP", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO records(computer_name, ip_address, status) VALUES(?, ?, 'Assigned')")) {
                ps.setString(1, name);
                ps.setString(2, ip);
                ps.executeUpdate();
            }

            txtName.setText("");
            txtIP.setText("");
            loadAll();
            Toast.success(this, "IP record added successfully");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    void deleteRecord() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a record from the table first.",
                    "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        row = table.convertRowIndexToModel(row);
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this record?",
                "Delete Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM records WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            loadAll();
            Toast.success(this, "Record deleted");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    void search(String key) {
        model.setRowCount(0);
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM records WHERE computer_name LIKE ? OR ip_address LIKE ?")) {
            ps.setString(1, "%" + key + "%");
            ps.setString(2, "%" + key + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("computer_name"),
                            rs.getString("ip_address"),
                            rs.getString("status")
                    });
                }
            }
            setDbState(true);
            updateFooter();
            showTableState();
            updateDeleteButton();
        } catch (Exception ex) {
            setDbState(false);
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    void loadAll() {
        model.setRowCount(0);
        try (Connection con = Database.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM records")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("computer_name"),
                        rs.getString("ip_address"),
                        rs.getString("status")
                });
            }
            setDbState(true);
            updateStats();
            updateFooter();
            showTableState();
            updateDeleteButton();
        } catch (Exception ex) {
            setDbState(false);
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /* ------------------------------------------------------------------ */
    /*  UI state helpers                                                    */
    /* ------------------------------------------------------------------ */

    private void updateStats() {
        int total = 0, assigned = 0, free = 0;
        try (Connection con = Database.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT status, COUNT(*) FROM records GROUP BY status")) {
            while (rs.next()) {
                String status = rs.getString(1);
                int count = rs.getInt(2);
                total += count;
                if ("Assigned".equalsIgnoreCase(status)) {
                    assigned = count;
                } else if ("Free".equalsIgnoreCase(status)) {
                    free = count;
                }
            }
        } catch (Exception ignored) {
            return;
        }

        cardTotal.setValue(String.valueOf(total));
        cardAssigned.setValue(String.valueOf(assigned));
        cardFree.setValue(String.valueOf(free));
        int util = total == 0 ? 0 : (int) Math.round(assigned * 100.0 / total);
        cardUtil.setValue(util + "%");
    }

    private void updateFooter() {
        int count = model.getRowCount();
        lblFooter.setText(count + (count == 1 ? " record" : " records"));
        lblUpdated.setText("Updated " + LocalTime.now()
                .format(DateTimeFormatter.ofPattern("hh:mm a")));
    }

    private void updateDeleteButton() {
        btnDelete.setEnabled(table.getSelectedRow() != -1);
    }

    private void showTableState() {
        tableCards.show(tableArea, model.getRowCount() == 0 ? "empty" : "table");
    }

    private void setDbState(boolean online) {
        dbDot.setForeground(online ? Theme.SUCCESS : Theme.DANGER);
        dbText.setText(online ? "MySQL Connected" : "MySQL Offline");
    }

    /* ------------------------------------------------------------------ */
    /*  Shortcuts, logout and entry point                                   */
    /* ------------------------------------------------------------------ */

    private void installShortcuts() {
        getRootPane().registerKeyboardAction(e -> txtName.requestFocusInWindow(),
                KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> txtSearch.requestFocusInWindow(),
                KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> loadAll(),
                KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        table.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "deleteRecord");
        table.getActionMap().put("deleteRecord", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRecord();
            }
        });
    }

    private void doLogout() {
        dispose();
        if (LoginDialog.showLogin()) {
            new MainApp().setVisible(true);
        } else {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        Theme.apply();
        SwingUtilities.invokeLater(() -> {
            if (LoginDialog.showLogin()) {
                new MainApp().setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}
