package com.studentid.ui;

import com.studentid.db.DBConnection;
import com.studentid.model.Student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.*;
import javax.imageio.ImageIO;

/**
 * StudentForm — Add, update and delete student records.
 * Includes photo upload with live preview and full input validation.
 */
public class StudentForm extends JFrame {

    // ── State ─────────────────────────────────────────────────────────────────
    private final Student editStudent; // null ➜ Add mode, non-null ➜ Edit mode

    // ── Form fields ───────────────────────────────────────────────────────────
    private JTextField tfStudentId, tfName, tfCourse, tfPhone;
    private JComboBox<String> cbYear;
    private JTextField tfDob, tfAddress;
    private JTextArea  taAddress;
    private JLabel     lblPhotoPreview;
    private String     selectedPhotoPath = null;

    // ── Constructor ───────────────────────────────────────────────────────────
    public StudentForm(Student studentToEdit) {
        this.editStudent = studentToEdit;
        setTitle(studentToEdit == null ? "Add New Student" : "Edit Student");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(820, 650);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
        if (editStudent != null) populateFields(editStudent);
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.BG_LIGHT);
        setContentPane(root);

        // ── Title bar ─────────────────────────────────────────────────────────
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(UIConstants.PRIMARY);
        titleBar.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel lblTitle = new JLabel(editStudent == null ? "Add New Student" : "Edit Student");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        titleBar.add(lblTitle, BorderLayout.WEST);

        if (editStudent != null) {
            JLabel idLbl = new JLabel("ID: " + editStudent.getStudentId());
            idLbl.setFont(UIConstants.FONT_LABEL);
            idLbl.setForeground(new Color(200, 220, 255));
            titleBar.add(idLbl, BorderLayout.EAST);
        }
        root.add(titleBar, BorderLayout.NORTH);

        // ── Body ──────────────────────────────────────────────────────────────
        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setBackground(UIConstants.BG_LIGHT);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));
        root.add(body, BorderLayout.CENTER);

        // Left: Form fields
        body.add(buildFormPanel(), BorderLayout.CENTER);

        // Right: Photo section
        body.add(buildPhotoPanel(), BorderLayout.EAST);

        // ── Bottom button bar ─────────────────────────────────────────────────
        root.add(buildButtonBar(), BorderLayout.SOUTH);
    }

    // ── Form Panel ────────────────────────────────────────────────────────────
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER),
                new EmptyBorder(20, 24, 20, 24)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill    = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        gc.insets  = new Insets(6, 4, 6, 4);

        // Section label helper
        int row = 0;

        row = addSectionLabel(panel, "Student Information", row);

        // Row: Student ID  +  Name
        row = addFieldRow(panel, row, "Student ID *", "Full Name *",
                tfStudentId = makeField(), tfName = makeField());

        // Auto-generate ID in add mode
        if (editStudent == null) {
            tfStudentId.setText(DBConnection.getInstance().generateNextStudentId());
            tfStudentId.setEditable(false);
            tfStudentId.setBackground(new Color(0xF5F5F5));
        }

        // Row: Course  +  Year/Semester
        String[] years = {"1st Year / 1st Semester","1st Year / 2nd Semester",
                          "2nd Year / 3rd Semester","2nd Year / 4th Semester",
                          "3rd Year / 5th Semester","3rd Year / 6th Semester",
                          "4th Year / 7th Semester","4th Year / 8th Semester"};
        cbYear = new JComboBox<>(years);
        cbYear.setFont(UIConstants.FONT_INPUT);
        cbYear.setPreferredSize(new Dimension(200, UIConstants.INPUT_HEIGHT));
        row = addFieldRow(panel, row, "Course / Branch *", "Year / Semester *",
                tfCourse = makeField(), cbYear);

        row = addSectionLabel(panel, "Personal Details", row);

        // Row: DOB  +  Phone
        row = addFieldRow(panel, row, "Date of Birth * (yyyy-MM-dd)", "Phone Number *",
                tfDob = makeField(), tfPhone = makeField());

        // Address (full width)
        addLabelAt(panel, "Address *", row, 0, 2);
        row++;
        taAddress = new JTextArea(3, 20);
        taAddress.setFont(UIConstants.FONT_INPUT);
        taAddress.setLineWrap(true);
        taAddress.setWrapStyleWord(true);
        JScrollPane scrollAddr = new JScrollPane(taAddress);
        scrollAddr.setBorder(BorderFactory.createCompoundBorder(
                new UIConstants.RoundedBorder(UIConstants.BORDER, UIConstants.CORNER_RADIUS),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));

        gc.gridy = row; gc.gridx = 0; gc.gridwidth = 2;
        panel.add(scrollAddr, gc);
        gc.gridwidth = 1;

        return panel;
    }

    private int addSectionLabel(JPanel panel, String text, int row) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1; gc.gridwidth = 2;
        gc.gridy = row; gc.gridx = 0;
        gc.insets = new Insets(14, 4, 4, 4);

        JLabel lbl = new JLabel(text);
        lbl.setFont(UIConstants.FONT_SUBTITLE);
        lbl.setForeground(UIConstants.PRIMARY);
        lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, UIConstants.BORDER));
        lbl.setIconTextGap(8);
        panel.add(lbl, gc);
        return row + 1;
    }

    private int addFieldRow(JPanel panel, int row,
                            String label1, String label2,
                            Component field1, Component field2) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill    = GridBagConstraints.HORIZONTAL;
        gc.weightx = 0.5;
        gc.insets  = new Insets(2, 4, 2, 4);

        // Labels
        gc.gridy = row; gc.gridx = 0;
        panel.add(makeLabel(label1), gc);
        gc.gridx = 1;
        panel.add(makeLabel(label2), gc);
        row++;

        // Fields
        gc.gridy = row; gc.gridx = 0;
        panel.add(field1, gc);
        gc.gridx = 1;
        panel.add(field2, gc);
        return row + 1;
    }

    private void addLabelAt(JPanel p, String text, int row, int col, int span) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1; gc.gridwidth = span;
        gc.gridy = row; gc.gridx = col;
        gc.insets = new Insets(10, 4, 2, 4);
        p.add(makeLabel(text), gc);
    }

    // ── Photo Panel ───────────────────────────────────────────────────────────
    private JPanel buildPhotoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER),
                new EmptyBorder(20, 16, 20, 16)));
        panel.setPreferredSize(new Dimension(190, 0));

        JLabel title = new JLabel("Student Photo");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(UIConstants.PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(14));

        // Photo preview
        lblPhotoPreview = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                if (getIcon() == null) {
                    g2.setColor(UIConstants.BG_LIGHT);
                    g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
                    g2.setColor(UIConstants.BORDER);
                    g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                    g2.setColor(UIConstants.TEXT_MUTED);
                    g2.setFont(new Font("Segoe UI",Font.PLAIN,12));
                    String msg = "No photo";
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(msg, (getWidth()-fm.stringWidth(msg))/2, getHeight()/2+4);
                } else {
                    g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
                    g2.setClip(new java.awt.geom.RoundRectangle2D.Float(0,0,getWidth(),getHeight(),12,12));
                    super.paintComponent(g2);
                }
                g2.dispose();
            }
        };
        lblPhotoPreview.setPreferredSize(new Dimension(154, 190));
        lblPhotoPreview.setMaximumSize(new Dimension(154, 190));
        lblPhotoPreview.setAlignmentX(CENTER_ALIGNMENT);
        lblPhotoPreview.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(lblPhotoPreview);
        panel.add(Box.createVerticalStrut(14));

        JButton btnUpload = UIConstants.createButton("Upload Photo",
                UIConstants.SECONDARY, Color.WHITE);
        btnUpload.setMaximumSize(new Dimension(160, UIConstants.BUTTON_HEIGHT));
        btnUpload.setAlignmentX(CENTER_ALIGNMENT);
        btnUpload.addActionListener(e -> choosePhoto());
        panel.add(btnUpload);
        panel.add(Box.createVerticalStrut(8));

        JButton btnClear = UIConstants.createButton("✕ Clear Photo",
                UIConstants.DANGER, Color.WHITE);
        btnClear.setMaximumSize(new Dimension(160, UIConstants.BUTTON_HEIGHT));
        btnClear.setAlignmentX(CENTER_ALIGNMENT);
        btnClear.addActionListener(e -> { selectedPhotoPath = null; lblPhotoPreview.setIcon(null); lblPhotoPreview.repaint(); });
        panel.add(btnClear);
        panel.add(Box.createVerticalGlue());

        JLabel hint = new JLabel("<html><center>Supported:<br>JPG, PNG, GIF<br>Max 5 MB</center></html>");
        hint.setFont(UIConstants.FONT_SMALL);
        hint.setForeground(UIConstants.TEXT_MUTED);
        hint.setAlignmentX(CENTER_ALIGNMENT);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(hint);

        return panel;
    }

    // ── Button bar ────────────────────────────────────────────────────────────
    private JPanel buildButtonBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        bar.setBackground(new Color(0xF0F4FF));
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIConstants.BORDER));

        JButton btnCancel = UIConstants.createButton("Cancel", UIConstants.TEXT_MUTED, Color.WHITE);
        btnCancel.addActionListener(e -> dispose());
        bar.add(btnCancel);

        if (editStudent != null) {
            JButton btnDelete = UIConstants.createButton("Delete", UIConstants.DANGER, Color.WHITE);
            btnDelete.addActionListener(e -> deleteStudent());
            bar.add(btnDelete);
        }

        String saveLabel = editStudent == null ? "Save Student" : "Update Student";
        JButton btnSave = UIConstants.createButton(saveLabel, UIConstants.ACCENT, Color.WHITE);
        btnSave.setPreferredSize(new Dimension(170, UIConstants.BUTTON_HEIGHT));
        btnSave.addActionListener(e -> saveStudent());
        bar.add(btnSave);

        return bar;
    }

    // ── Logic ─────────────────────────────────────────────────────────────────

    /** Opens a JFileChooser to pick an image and shows preview. */
    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Student Photo");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Image Files (JPG, PNG, GIF)", "jpg","jpeg","png","gif"));
        chooser.setAcceptAllFileFilterUsed(false);

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (file.length() > 5 * 1024 * 1024) {
                showError("Image size must be 5 MB or less.");
                return;
            }
            selectedPhotoPath = file.getAbsolutePath();
            try {
                BufferedImage img = ImageIO.read(file);
                if (img == null) { showError("Cannot read image file."); return; }
                Image scaled = img.getScaledInstance(154, 190, Image.SCALE_SMOOTH);
                lblPhotoPreview.setIcon(new ImageIcon(scaled));
                lblPhotoPreview.repaint();
            } catch (Exception ex) {
                showError("Error loading image: " + ex.getMessage());
            }
        }
    }

    /** Validates all fields then inserts or updates the student record. */
    private void saveStudent() {
        // ── Validation ────────────────────────────────────────────────────────
        String id      = tfStudentId.getText().trim();
        String name    = tfName.getText().trim();
        String course  = tfCourse.getText().trim();
        String year    = (String) cbYear.getSelectedItem();
        String dob     = tfDob.getText().trim();
        String phone   = tfPhone.getText().trim();
        String address = taAddress.getText().trim();

        if (name.isEmpty() || course.isEmpty() || dob.isEmpty()
                || phone.isEmpty() || address.isEmpty()) {
            showError("Please fill in all required fields (*).");
            return;
        }
        if (!phone.matches("\\d{10}")) {
            showError("Phone number must be exactly 10 digits.");
            return;
        }
        if (!dob.matches("\\d{4}-\\d{2}-\\d{2}")) {
            showError("Date of Birth must be in yyyy-MM-dd format.");
            return;
        }

        try {
            Connection conn = DBConnection.getInstance().getConnection();

            if (editStudent == null) {
                // INSERT
                String sql = "INSERT INTO students (student_id,name,course,year,dob,phone,address,photo_path) VALUES(?,?,?,?,?,?,?,?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, id);
                ps.setString(2, name);
                ps.setString(3, course);
                ps.setString(4, year);
                ps.setString(5, dob);
                ps.setString(6, phone);
                ps.setString(7, address);
                ps.setString(8, selectedPhotoPath);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student added successfully!\nID: " + id,
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                // UPDATE
                String sql = "UPDATE students SET name=?,course=?,year=?,dob=?,phone=?,address=?,photo_path=? WHERE student_id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, name);
                ps.setString(2, course);
                ps.setString(3, year);
                ps.setString(4, dob);
                ps.setString(5, phone);
                ps.setString(6, address);
                ps.setString(7, selectedPhotoPath != null ? selectedPhotoPath : editStudent.getPhotoPath());
                ps.setString(8, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student updated successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            }
            dispose();

        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    /** Deletes the student after confirmation. */
    private void deleteStudent() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete student " + editStudent.getStudentId() + "?\n"
                + "Name: " + editStudent.getName() + "\n\nThis action cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                Connection conn = DBConnection.getInstance().getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM students WHERE student_id = ?");
                ps.setString(1, editStudent.getStudentId());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student deleted.",
                        "Deleted", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (SQLException ex) {
                showError("Database error: " + ex.getMessage());
            }
        }
    }

    /** Fills the form fields when editing. */
    private void populateFields(Student s) {
        tfStudentId.setText(s.getStudentId());
        tfStudentId.setEditable(false);
        tfStudentId.setBackground(new Color(0xF5F5F5));
        tfName.setText(s.getName());
        tfCourse.setText(s.getCourse());
        tfDob.setText(s.getDob());
        tfPhone.setText(s.getPhone());
        taAddress.setText(s.getAddress());
        for (int i = 0; i < cbYear.getItemCount(); i++) {
            if (cbYear.getItemAt(i).equals(s.getYear())) {
                cbYear.setSelectedIndex(i);
                break;
            }
        }
        selectedPhotoPath = s.getPhotoPath();
        if (s.hasPhoto()) {
            try {
                BufferedImage img = ImageIO.read(new File(s.getPhotoPath()));
                Image scaled = img.getScaledInstance(154, 190, Image.SCALE_SMOOTH);
                lblPhotoPreview.setIcon(new ImageIcon(scaled));
            } catch (Exception ignored) {}
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JTextField makeField() { return UIConstants.createTextField(); }
    private JLabel     makeLabel(String t) { return UIConstants.createLabel(t); }
    private void       showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }
}