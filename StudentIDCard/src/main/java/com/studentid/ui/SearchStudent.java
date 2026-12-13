package com.studentid.ui;

import com.studentid.db.DBConnection;
import com.studentid.model.Student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SearchStudent — Search students by ID or Name.
 * Displays results in a JTable with Edit, View ID Card, and Delete actions.
 */
public class SearchStudent extends JFrame {

    // ── Widgets ───────────────────────────────────────────────────────────────
    private JTextField          tfSearch;
    private JComboBox<String>   cbSearchBy;
    private JTable              table;
    private DefaultTableModel   tableModel;
    private JLabel              lblResultCount;

    // ── Column headers ────────────────────────────────────────────────────────
    private static final String[] COLUMNS =
            {"Student ID", "Name", "Course", "Year / Semester", "DOB", "Phone", "Photo"};

    // ── Constructor ───────────────────────────────────────────────────────────
    public SearchStudent() {
        setTitle("Search Students");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1050, 660);
        setLocationRelativeTo(null);
        buildUI();
        loadAllStudents();   // show all students on open
    }

    // ── UI Builder ────────────────────────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.BG_LIGHT);
        setContentPane(root);

        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.PRIMARY);
        header.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel lblTitle = new JLabel("Student Search");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        header.add(lblTitle, BorderLayout.WEST);

        JButton btnAddNew = UIConstants.createButton("+ Add New Student", UIConstants.ACCENT, Color.WHITE);
        btnAddNew.addActionListener(e -> { new StudentForm(null).setVisible(true); });
        header.add(btnAddNew, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // ── Search bar ────────────────────────────────────────────────────────
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        searchBar.setBackground(Color.WHITE);
        searchBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.BORDER));

        JLabel lblBy = new JLabel("Search by:");
        lblBy.setFont(UIConstants.FONT_LABEL_B);
        lblBy.setForeground(UIConstants.PRIMARY);
        searchBar.add(lblBy);

        cbSearchBy = new JComboBox<>(new String[]{"All Fields", "Student ID", "Name", "Course"});
        cbSearchBy.setFont(UIConstants.FONT_INPUT);
        cbSearchBy.setPreferredSize(new Dimension(150, UIConstants.INPUT_HEIGHT));
        searchBar.add(cbSearchBy);

        tfSearch = UIConstants.createTextField();
        tfSearch.setPreferredSize(new Dimension(320, UIConstants.INPUT_HEIGHT));
        tfSearch.setToolTipText("Type to search students...");
        searchBar.add(tfSearch);

        JButton btnSearch = UIConstants.createButton("🔍 Search", UIConstants.PRIMARY, Color.WHITE);
        btnSearch.addActionListener(e -> doSearch());
        searchBar.add(btnSearch);

        JButton btnClear = UIConstants.createButton("✕ Clear", UIConstants.TEXT_MUTED, Color.WHITE);
        btnClear.addActionListener(e -> { tfSearch.setText(""); loadAllStudents(); });
        searchBar.add(btnClear);

        lblResultCount = new JLabel("Loading...");
        lblResultCount.setFont(UIConstants.FONT_SMALL);
        lblResultCount.setForeground(UIConstants.TEXT_MUTED);
        searchBar.add(Box.createHorizontalStrut(20));
        searchBar.add(lblResultCount);

        root.add(searchBar, BorderLayout.NORTH);
        // Note: we already set NORTH to header; put search under it using a combined top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(header,    BorderLayout.NORTH);
        topPanel.add(searchBar, BorderLayout.SOUTH);
        root.add(topPanel, BorderLayout.NORTH);

        // ── Table ─────────────────────────────────────────────────────────────
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        // ── Action bar ────────────────────────────────────────────────────────
        root.add(buildActionBar(), BorderLayout.SOUTH);

        // ── Events ───────────────────────────────────────────────────────────
        tfSearch.addActionListener(e -> doSearch());
        tfSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { if (tfSearch.getText().isEmpty()) loadAllStudents(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { if (tfSearch.getText().isEmpty()) loadAllStudents(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) viewIDCard();
            }
        });
    }

    // ── Table styling ─────────────────────────────────────────────────────────
    private void styleTable(JTable t) {
        t.setFont(UIConstants.FONT_LABEL);
        t.setRowHeight(36);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(UIConstants.ROW_SELECTED);
        t.setSelectionForeground(UIConstants.PRIMARY);
        t.setFillsViewportHeight(true);

        // Header
        JTableHeader header = t.getTableHeader();
        header.setFont(UIConstants.FONT_TABLE_H);
        header.setBackground(UIConstants.PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);

        // Column widths
        int[] widths = {110, 200, 220, 200, 110, 120, 80};
        for (int i = 0; i < widths.length && i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Row renderer
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                if (sel) {
                    setBackground(UIConstants.ROW_SELECTED);
                    setForeground(UIConstants.PRIMARY);
                } else {
                    setBackground(row % 2 == 0 ? Color.WHITE : UIConstants.ROW_ALT);
                    setForeground(Color.DARK_GRAY);
                    if (col == 0) {  // student ID column — highlight
                        setFont(UIConstants.FONT_LABEL_B);
                        setForeground(UIConstants.PRIMARY);
                    }
                    if (col == 6) {  // photo column
                        String v = val == null ? "" : val.toString();
                        setText(v.equals("Yes") ? "Yes" : "No");
                        setForeground(v.equals("Yes") ? UIConstants.SUCCESS : UIConstants.TEXT_MUTED);
                    }
                }
                return this;
            }
        });
    }

    // ── Action bar ────────────────────────────────────────────────────────────
    private JPanel buildActionBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIConstants.BORDER));

        JButton btnEdit = UIConstants.createButton("Edit", UIConstants.SECONDARY, Color.WHITE);
        btnEdit.addActionListener(e -> editSelected());
        bar.add(btnEdit);

        JButton btnID = UIConstants.createButton("View ID Card", UIConstants.PRIMARY, Color.WHITE);
        btnID.setPreferredSize(new Dimension(160, UIConstants.BUTTON_HEIGHT));
        btnID.addActionListener(e -> viewIDCard());
        bar.add(btnID);

        JButton btnDel = UIConstants.createButton("Delete", UIConstants.DANGER, Color.WHITE);
        btnDel.addActionListener(e -> deleteSelected());
        bar.add(btnDel);

        JLabel tip = new JLabel("  Double-click a row to view ID card");
        tip.setFont(UIConstants.FONT_SMALL);
        tip.setForeground(UIConstants.TEXT_MUTED);
        bar.add(tip);

        return bar;
    }

    // ── Data ──────────────────────────────────────────────────────────────────
    private void loadAllStudents() {
        loadStudents("SELECT * FROM students ORDER BY created_at DESC", null, null);
    }

    private void doSearch() {
        String query = tfSearch.getText().trim();
        if (query.isEmpty()) { loadAllStudents(); return; }

        String field = (String) cbSearchBy.getSelectedItem();
        String sql;
        String param = "%" + query + "%";

        switch (field) {
            case "Student ID" ->
                    sql = "SELECT * FROM students WHERE student_id LIKE ? ORDER BY student_id";
            case "Name" ->
                    sql = "SELECT * FROM students WHERE name LIKE ? ORDER BY name";
            case "Course" ->
                    sql = "SELECT * FROM students WHERE course LIKE ? ORDER BY course";
            default ->  // All Fields
                    sql = "SELECT * FROM students WHERE student_id LIKE ? OR name LIKE ? OR course LIKE ? ORDER BY student_id";
        }
        loadStudents(sql, param, field);
    }

    private void loadStudents(String sql, String param, String field) {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            if (param != null) {
                if ("All Fields".equals(field) || field == null) {
                    ps.setString(1, param);
                    ps.setString(2, param);
                    ps.setString(3, param);
                } else {
                    ps.setString(1, param);
                }
            }
            ResultSet rs = ps.executeQuery();
            int count = 0;
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("student_id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getString("year"),
                        rs.getString("dob"),
                        rs.getString("phone"),
                        rs.getString("photo_path") != null ? "Yes" : "No"
                });
                count++;
            }
            lblResultCount.setText(count + " student" + (count != 1 ? "s" : "") + " found");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Actions ───────────────────────────────────────────────────────────────
    private Student getSelectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student from the table.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String id = tableModel.getValueAt(row, 0).toString();
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM students WHERE student_id = ?");
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Student(
                        rs.getString("student_id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getString("year"),
                        rs.getString("dob"),
                        rs.getString("phone"),
                        rs.getString("address"),
                        rs.getString("photo_path"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    private void editSelected() {
        Student s = getSelectedStudent();
        if (s != null) new StudentForm(s).setVisible(true);
    }

    private void viewIDCard() {
        Student s = getSelectedStudent();
        if (s != null) new IDCardGenerator(s).setVisible(true);
    }

    private void deleteSelected() {
        Student s = getSelectedStudent();
        if (s == null) return;

        int choice = JOptionPane.showConfirmDialog(this,
                "Delete student: " + s.getName() + " (" + s.getStudentId() + ")?\nThis cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                Connection conn = DBConnection.getInstance().getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM students WHERE student_id = ?");
                ps.setString(1, s.getStudentId());
                ps.executeUpdate();
                loadAllStudents();
                JOptionPane.showMessageDialog(this, "Student deleted successfully.",
                        "Deleted", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}