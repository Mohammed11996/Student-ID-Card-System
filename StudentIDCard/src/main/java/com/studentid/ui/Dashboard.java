package com.studentid.ui;

import com.studentid.db.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * Dashboard — Main navigation hub after login.
 * Shows quick-stats cards and navigation to all modules.
 */
public class Dashboard extends JFrame {

    public Dashboard() {
        setTitle("Student ID Card System — Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.BG_LIGHT);
        setContentPane(root);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMain(),    BorderLayout.CENTER);
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0,           UIConstants.PRIMARY_DARK,
                        0, getHeight(), UIConstants.SECONDARY);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setOpaque(false); // gradient handled in paintComponent

        // ── Brand header ──
        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(24, 20, 20, 20));

        JPanel logoCircle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIConstants.ACCENT);
                g2.fillOval(0, 0, 54, 54);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                g2.drawString("SI", 11, 37);
                g2.dispose();
            }
        };
        logoCircle.setOpaque(false);
        logoCircle.setPreferredSize(new Dimension(54, 54));
        logoCircle.setMaximumSize(new Dimension(54, 54));
        logoCircle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblApp = new JLabel("ID Card System");
        lblApp.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblApp.setForeground(Color.WHITE);
        lblApp.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Admin Panel");
        lblSub.setFont(UIConstants.FONT_SMALL);
        lblSub.setForeground(new Color(255, 255, 255, 150));
        lblSub.setAlignmentX(LEFT_ALIGNMENT);

        brand.add(logoCircle);
        brand.add(Box.createVerticalStrut(12));
        brand.add(lblApp);
        brand.add(lblSub);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(230, 1));
        sep.setForeground(new Color(255, 255, 255, 50));

        sidebar.add(brand);
        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(10));

        // ── Nav items ──
        String[] navLabels = {"Dashboard", "Add Student", "Manage Students",
                              "Search Students", "Generate ID Card", "Print / Export"};
        Color[]  navColors = {UIConstants.ACCENT,       new Color(0x66BB6A),
                              new Color(0x42A5F5),       new Color(0xFFCA28),
                              new Color(0xEF5350),       new Color(0xAB47BC)};

        for (int i = 0; i < navLabels.length; i++) {
            sidebar.add(buildNavItem(i, navLabels[i], navColors[i], i == 0));
        }

        sidebar.add(Box.createVerticalGlue());

        // ── Logout ──
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        logoutPanel.setOpaque(false);
        JButton btnLogout = new JButton("<< Logout");
        btnLogout.setFont(UIConstants.FONT_BUTTON);
        btnLogout.setForeground(new Color(255, 180, 180));
        btnLogout.setBorderPainted(false);
        btnLogout.setContentAreaFilled(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> { dispose(); new Login().setVisible(true); });
        logoutPanel.add(btnLogout);
        sidebar.add(logoutPanel);

        return sidebar;
    }

    /**
     * Builds a single sidebar nav item.
     *
     * FIX: The old code used setOpaque(true) + new Color(0,0,0,0) which is
     * undefined in Swing and causes ghost/artifact rendering on hover.
     *
     * Fix: setOpaque(false) on the panel and paint ALL backgrounds — including
     * hover and active states — entirely inside paintComponent(). This way
     * Swing never tries to fill an opaque component with a transparent color.
     */
    private JPanel buildNavItem(int idx, String label, Color dotColor, boolean initiallyActive) {
        // Mutable flag wrapped in array so lambda can write to it
        final boolean[] active = {initiallyActive};
        final boolean[] hovered = {false};

        JPanel nav = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);

                // ── Background ──
                if (active[0]) {
                    g2.setColor(new Color(255, 255, 255, 45));
                    g2.fillRoundRect(6, 2, getWidth() - 12, getHeight() - 4, 10, 10);
                } else if (hovered[0]) {
                    g2.setColor(new Color(255, 255, 255, 25));
                    g2.fillRoundRect(6, 2, getWidth() - 12, getHeight() - 4, 10, 10);
                }
                // If neither active nor hovered → paint nothing (transparent)

                // ── Colored dot ──
                g2.setColor(dotColor);
                g2.fillOval(16, getHeight() / 2 - 5, 10, 10);

                g2.dispose();
                super.paintComponent(g); // paint children (the label) on top
            }
        };

        // CRITICAL: must be false so the gradient sidebar shows through
        nav.setOpaque(false);
        nav.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nav.setMaximumSize(new Dimension(230, 46));
        nav.setPreferredSize(new Dimension(230, 46));
        // Left inset: 16px dot area (x=16, width=10) + 10px gap = 36px before label
        nav.setBorder(new EmptyBorder(0, 36, 0, 12));

        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_LABEL);
        lbl.setForeground(Color.WHITE);
        // Opaque=false so label background doesn't block the panel's paintComponent
        lbl.setOpaque(false);
        nav.add(lbl, BorderLayout.CENTER);

        nav.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { handleNav(idx); }
            @Override public void mouseEntered(MouseEvent e) {
                hovered[0] = true;
                nav.repaint();
            }
            @Override public void mouseExited(MouseEvent e) {
                hovered[0] = false;
                nav.repaint();
            }
        });

        return nav;
    }

    private void handleNav(int idx) {
        switch (idx) {
            case 0: /* already on dashboard */ break;
            case 1: new StudentForm(null).setVisible(true); break;
            case 2: new StudentForm(null).setVisible(true); break;
            case 3: new SearchStudent().setVisible(true); break;
            case 4: new SearchStudent().setVisible(true); break;
            case 5: new SearchStudent().setVisible(true); break;
        }
    }

    // ── Main content area ─────────────────────────────────────────────────────
    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UIConstants.BG_LIGHT);
        main.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel lblTitle = new JLabel("Dashboard");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(UIConstants.PRIMARY);

        JLabel lblDate = new JLabel(
                "Today: " + new java.text.SimpleDateFormat("EEEE, dd MMMM yyyy")
                        .format(new java.util.Date()));
        lblDate.setFont(UIConstants.FONT_SMALL);
        lblDate.setForeground(UIConstants.TEXT_MUTED);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle);
        titleBox.add(lblDate);
        header.add(titleBox, BorderLayout.WEST);
        main.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(20, 0, 0, 0));

        content.add(buildStatsRow());
        content.add(Box.createVerticalStrut(28));

        JLabel qh = new JLabel("Quick Actions");
        qh.setFont(UIConstants.FONT_SUBTITLE);
        qh.setForeground(UIConstants.PRIMARY);
        qh.setAlignmentX(LEFT_ALIGNMENT);
        content.add(qh);
        content.add(Box.createVerticalStrut(14));
        content.add(buildActionCards());
        content.add(Box.createVerticalStrut(28));

        JLabel rh = new JLabel("Recently Added Students");
        rh.setFont(UIConstants.FONT_SUBTITLE);
        rh.setForeground(UIConstants.PRIMARY);
        rh.setAlignmentX(LEFT_ALIGNMENT);
        content.add(rh);
        content.add(Box.createVerticalStrut(14));
        content.add(buildRecentTable());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        main.add(scroll, BorderLayout.CENTER);

        return main;
    }

    // ── Stats cards ───────────────────────────────────────────────────────────
    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        row.setAlignmentX(LEFT_ALIGNMENT);

        int totalStudents = 0, withPhotos = 0, courses = 0;
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            ResultSet rs = conn.createStatement()
                    .executeQuery("SELECT COUNT(*) FROM students");
            if (rs.next()) totalStudents = rs.getInt(1);

            rs = conn.createStatement()
                    .executeQuery("SELECT COUNT(*) FROM students WHERE photo_path IS NOT NULL");
            if (rs.next()) withPhotos = rs.getInt(1);

            rs = conn.createStatement()
                    .executeQuery("SELECT COUNT(DISTINCT course) FROM students");
            if (rs.next()) courses = rs.getInt(1);
        } catch (Exception ex) { /* show zeros if DB unavailable */ }

        row.add(statCard("Total Students", String.valueOf(totalStudents), UIConstants.PRIMARY,   "S",  "Students"));
        row.add(statCard("With Photos",    String.valueOf(withPhotos),    UIConstants.SECONDARY, "P",  "Photos"));
        row.add(statCard("Courses",        String.valueOf(courses),        UIConstants.ACCENT,    "C",  "Courses"));
        row.add(statCard("IDs Generated",  String.valueOf(totalStudents),  new Color(0x2E7D32),   "ID", "IDs"));
        return row;
    }

    private JPanel statCard(String label, String value, Color color,
                             String initials, String shortLabel) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, 6, getHeight(), 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(14, 20, 14, 16));

        JPanel iconCircle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(color);
                g2.setFont(new Font("Segoe UI", Font.BOLD,
                        initials.length() > 1 ? 10 : 14));
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth()  - fm.stringWidth(initials)) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(initials, tx, ty);
                g2.dispose();
            }
        };
        iconCircle.setOpaque(false);
        iconCircle.setPreferredSize(new Dimension(44, 44));

        card.add(iconCircle, BorderLayout.WEST);

        JPanel textBox = new JPanel();
        textBox.setLayout(new BoxLayout(textBox, BoxLayout.Y_AXIS));
        textBox.setOpaque(false);
        textBox.setBorder(new EmptyBorder(0, 14, 0, 0));

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valLbl.setForeground(color);

        JLabel nameLbl = new JLabel(label);
        nameLbl.setFont(UIConstants.FONT_SMALL);
        nameLbl.setForeground(UIConstants.TEXT_MUTED);

        textBox.add(valLbl);
        textBox.add(nameLbl);
        card.add(textBox, BorderLayout.CENTER);

        return card;
    }

    // ── Action cards ──────────────────────────────────────────────────────────
    private JPanel buildActionCards() {
        JPanel grid = new JPanel(new GridLayout(1, 3, 16, 0));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        grid.setAlignmentX(LEFT_ALIGNMENT);

        grid.add(actionCard("Add Student",      "Register a new student",       UIConstants.ACCENT,    () -> new StudentForm(null).setVisible(true)));
        grid.add(actionCard("Search Student",   "Find students by ID or name",   UIConstants.SECONDARY, () -> new SearchStudent().setVisible(true)));
        grid.add(actionCard("Generate ID Card", "Create & preview ID cards",     UIConstants.PRIMARY,   () -> new SearchStudent().setVisible(true)));
        return grid;
    }

    private JPanel actionCard(String title, String desc, Color color, Runnable action) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(20, 22, 20, 22));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { action.run(); }
        });

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setOpaque(false);

        JLabel lblDesc = new JLabel(desc);
        lblDesc.setFont(UIConstants.FONT_SMALL);
        lblDesc.setForeground(new Color(255, 255, 255, 200));
        lblDesc.setOpaque(false);

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.add(lblTitle);
        box.add(Box.createVerticalStrut(6));
        box.add(lblDesc);
        card.add(box, BorderLayout.CENTER);

        JLabel arrow = new JLabel("  >");
        arrow.setFont(new Font("Segoe UI", Font.BOLD, 20));
        arrow.setForeground(new Color(255, 255, 255, 180));
        arrow.setOpaque(false);
        card.add(arrow, BorderLayout.EAST);

        return card;
    }

    // ── Recent students table ─────────────────────────────────────────────────
    private JPanel buildRecentTable() {
        String[] cols = {"Student ID", "Name", "Course", "Year", "Phone"};
        Object[][] data = fetchRecentStudents();

        JTable table = new JTable(data, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table.setFont(UIConstants.FONT_LABEL);
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(UIConstants.FONT_TABLE_H);
        table.getTableHeader().setBackground(UIConstants.PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));

        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                if (sel) { setBackground(UIConstants.ROW_SELECTED); }
                else     { setBackground(row % 2 == 0 ? Color.WHITE : UIConstants.ROW_ALT); }
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER));
        scroll.setPreferredSize(new Dimension(0, 220));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));
        wrapper.add(scroll);

        JButton btnSeeAll = UIConstants.createButton("See All Students >>", UIConstants.PRIMARY, Color.WHITE);
        btnSeeAll.setPreferredSize(new Dimension(200, 36));
        btnSeeAll.addActionListener(e -> new SearchStudent().setVisible(true));
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 10));
        btnRow.setOpaque(false);
        btnRow.add(btnSeeAll);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(wrapper, BorderLayout.CENTER);
        panel.add(btnRow,  BorderLayout.SOUTH);
        return panel;
    }

    private Object[][] fetchRecentStudents() {
        java.util.List<Object[]> rows = new java.util.ArrayList<>();
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            String sql = "SELECT student_id,name,course,year,phone FROM students ORDER BY created_at DESC LIMIT 10";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getString("student_id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getString("year"),
                        rs.getString("phone")
                });
            }
        } catch (Exception ex) {
            System.err.println("fetchRecentStudents: " + ex.getMessage());
        }
        return rows.isEmpty()
                ? new Object[][]{{"—", "No students yet", "—", "—", "—"}}
                : rows.toArray(new Object[0][]);
    }
}
