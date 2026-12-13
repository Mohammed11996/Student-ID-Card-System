package com.studentid.ui;

import com.studentid.db.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Login — Admin login screen with animated gradient background.
 * Validates credentials from the MySQL admins table.
 */
public class Login extends JFrame {

    // ── Widgets ───────────────────────────────────────────────────────────────
    private JTextField     tfUsername;
    private JPasswordField pfPassword;
    private JButton        btnLogin;
    private JLabel         lblError;

    // ── Animation ─────────────────────────────────────────────────────────────
    private float gradientShift = 0f;
    private Timer animTimer;

    // ── Constructor ───────────────────────────────────────────────────────────
    public Login() {
        setTitle("Student ID Card System — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);                         // custom titlebar feel
        setSize(900, 560);
        setLocationRelativeTo(null);
        setShape(new RoundRectangle2D.Double(0, 0, 900, 560, 20, 20));

        buildUI();
        startAnimation();
    }

    // ── UI Builder ────────────────────────────────────────────────────────────
    private void buildUI() {
        // Root panel with animated gradient
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);

                // Animated gradient background
                int shift = (int)(gradientShift * 50);
                GradientPaint gp = new GradientPaint(
                        shift, 0,           UIConstants.PRIMARY_DARK,
                        getWidth(), getHeight(), new Color(0x283593));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // Decorative circles
                g2.setColor(new Color(255, 255, 255, 15));
                g2.fillOval(-80 + shift / 2, -80, 300, 300);
                g2.fillOval(getWidth() - 150, getHeight() - 150, 280, 280);
                g2.setColor(new Color(255, 255, 255, 8));
                g2.fillOval(100, getHeight() / 2 - 80, 200, 200);
            }
        };
        setContentPane(root);

        // ── Left: Branding panel ──────────────────────────────────────────────
        JPanel leftPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                // transparent — shows root gradient
            }
        };
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new GridBagLayout());
        leftPanel.setPreferredSize(new Dimension(420, 560));

        JPanel brandBox = new JPanel();
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandBox.setOpaque(false);

        // Logo circle
        JPanel logo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);

                // Outer ring
                g2.setColor(new Color(255, 255, 255, 60));
                g2.fillOval(5, 5, 110, 110);
                // Inner fill
                g2.setColor(UIConstants.ACCENT);
                g2.fillOval(15, 15, 90, 90);
                // Graduation cap icon (simplified)
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 36));
                FontMetrics fm = g2.getFontMetrics();
                String icon = "🎓";
                g2.drawString("S", 42, 73);
                g2.dispose();
            }
        };
        logo.setOpaque(false);
        logo.setPreferredSize(new Dimension(120, 120));
        logo.setMaximumSize(new Dimension(120, 120));
        logo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lblSystem = new JLabel("Student ID Card");
        lblSystem.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblSystem.setForeground(Color.WHITE);
        lblSystem.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lblSystem2 = new JLabel("Generation System");
        lblSystem2.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblSystem2.setForeground(Color.WHITE);
        lblSystem2.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lblTagline = new JLabel("Springfield Institute of Technology");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTagline.setForeground(new Color(255, 255, 255, 180));
        lblTagline.setAlignmentX(CENTER_ALIGNMENT);

        // Separator line
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(260, 1));
        sep.setForeground(new Color(255, 255, 255, 80));

        // Feature list — use painted bullet dots instead of Unicode symbols
        String[] featureTexts = {"Manage Student Records",
                                 "Generate ID Cards",
                                 "QR Code Integration",
                                 "Export PDF / PNG"};
        brandBox.add(logo);
        brandBox.add(Box.createVerticalStrut(20));
        brandBox.add(lblSystem);
        brandBox.add(lblSystem2);
        brandBox.add(Box.createVerticalStrut(8));
        brandBox.add(lblTagline);
        brandBox.add(Box.createVerticalStrut(24));
        brandBox.add(sep);
        brandBox.add(Box.createVerticalStrut(20));
        for (String f : featureTexts) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
            row.setOpaque(false);
            row.setAlignmentX(CENTER_ALIGNMENT);

            // Painted amber bullet dot
            JPanel dot = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                       RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(UIConstants.ACCENT);
                    g2.fillOval(0, 2, 8, 8);
                    g2.dispose();
                }
            };
            dot.setOpaque(false);
            dot.setPreferredSize(new Dimension(8, 14));

            JLabel fl = new JLabel(f);
            fl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            fl.setForeground(new Color(200, 220, 255));
            row.add(dot);
            row.add(fl);
            row.setMaximumSize(new Dimension(300, 28));
            brandBox.add(row);
            brandBox.add(Box.createVerticalStrut(4));
        }

        leftPanel.add(brandBox);
        root.add(leftPanel, BorderLayout.WEST);

        // ── Right: Login card ─────────────────────────────────────────────────
        JPanel rightWrapper = new JPanel(new GridBagLayout());
        rightWrapper.setOpaque(false);

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 240));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(360, 400));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(8, 30, 8, 30);
        gc.fill    = GridBagConstraints.HORIZONTAL;
        gc.gridx   = 0;
        gc.weightx = 1;

        // Title
        JLabel lblTitle = new JLabel("Admin Login");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(UIConstants.PRIMARY);
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        gc.gridy = 0; gc.insets = new Insets(28, 30, 4, 30);
        card.add(lblTitle, gc);

        JLabel lblSub = new JLabel("Sign in to your account");
        lblSub.setFont(UIConstants.FONT_SMALL);
        lblSub.setForeground(UIConstants.TEXT_MUTED);
        lblSub.setHorizontalAlignment(SwingConstants.CENTER);
        gc.gridy = 1; gc.insets = new Insets(0, 30, 20, 30);
        card.add(lblSub, gc);

        // Username
        gc.insets = new Insets(6, 30, 2, 30);
        gc.gridy  = 2;
        card.add(makeFieldLabel("Username"), gc);

        tfUsername = makeStyledTextField();
        gc.gridy = 3; gc.insets = new Insets(0, 30, 10, 30);
        card.add(tfUsername, gc);

        // Password
        gc.gridy = 4; gc.insets = new Insets(6, 30, 2, 30);
        card.add(makeFieldLabel("Password"), gc);

        pfPassword = new JPasswordField();
        pfPassword.setFont(UIConstants.FONT_INPUT);
        pfPassword.setPreferredSize(new Dimension(300, UIConstants.INPUT_HEIGHT));
        pfPassword.setBorder(BorderFactory.createCompoundBorder(
                new UIConstants.RoundedBorder(UIConstants.BORDER, UIConstants.CORNER_RADIUS),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        gc.gridy = 5; gc.insets = new Insets(0, 30, 10, 30);
        card.add(pfPassword, gc);

        // Error label
        lblError = new JLabel(" ");
        lblError.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblError.setForeground(UIConstants.DANGER);
        lblError.setHorizontalAlignment(SwingConstants.CENTER);
        gc.gridy = 6; gc.insets = new Insets(0, 30, 6, 30);
        card.add(lblError, gc);

        // Login button
        btnLogin = UIConstants.createButton("  Sign In  ", UIConstants.ACCENT, Color.WHITE);
        btnLogin.setPreferredSize(new Dimension(300, 44));
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 15));
        gc.gridy = 7; gc.insets = new Insets(4, 30, 28, 30);
        card.add(btnLogin, gc);

        // Close button top-right
        JButton btnClose = new JButton("X");
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setFocusPainted(false);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnClose.setForeground(UIConstants.TEXT_MUTED);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> System.exit(0));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        topBar.setOpaque(false);
        topBar.add(btnClose);

        // Assemble card in wrapper
        JPanel cardWithBar = new JPanel(new BorderLayout());
        cardWithBar.setOpaque(false);
        cardWithBar.add(topBar,  BorderLayout.NORTH);
        cardWithBar.add(card,    BorderLayout.CENTER);

        rightWrapper.add(cardWithBar);
        root.add(rightWrapper, BorderLayout.CENTER);

        // ── Version footer ────────────────────────────────────────────────────
        JLabel lblVersion = new JLabel("v1.0  •  Student ID Card System");
        lblVersion.setFont(UIConstants.FONT_SMALL);
        lblVersion.setForeground(new Color(255, 255, 255, 120));
        lblVersion.setHorizontalAlignment(SwingConstants.CENTER);
        lblVersion.setBorder(new EmptyBorder(0, 0, 10, 0));
        root.add(lblVersion, BorderLayout.SOUTH);

        // ── Events ───────────────────────────────────────────────────────────
        btnLogin.addActionListener(e -> doLogin());
        pfPassword.addActionListener(e -> doLogin());
        tfUsername.addActionListener(e -> pfPassword.requestFocus());

        // Drag-to-move (since window is undecorated)
        addDragSupport(root);
    }

    // ── Login logic ───────────────────────────────────────────────────────────
    private void doLogin() {
        String user = tfUsername.getText().trim();
        String pass = new String(pfPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            lblError.setText("Username and password are required.");
            shake(this);
            return;
        }

        try {
            DBConnection db = DBConnection.getInstance();
            if (db.validateAdmin(user, pass)) {
                lblError.setText(" ");
                dispose();
                SwingUtilities.invokeLater(() -> new Dashboard().setVisible(true));
            } else {
                lblError.setText("Invalid credentials. Please try again.");
                pfPassword.setText("");
                shake(this);
            }
        } catch (Exception ex) {
            lblError.setText("Database error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // ── Animation helpers ─────────────────────────────────────────────────────
    private void startAnimation() {
        animTimer = new Timer(50, e -> {
            gradientShift = (gradientShift + 0.01f) % 1f;
            repaint();
        });
        animTimer.start();
    }

    private void shake(Component comp) {
        final int[] delta = {-10, 10, -8, 8, -5, 5, -3, 3, 0};
        Timer t = new Timer(30, null);
        final int[] i = {0};
        t.addActionListener(e -> {
            comp.setLocation(comp.getX() + delta[i[0]], comp.getY());
            if (++i[0] >= delta.length) t.stop();
        });
        t.start();
    }

    private void addDragSupport(JPanel panel) {
        final Point[] offset = {null};
        panel.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                offset[0] = e.getPoint();
            }
        });
        panel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                if (offset[0] != null) {
                    Point loc = getLocation();
                    setLocation(loc.x + e.getX() - offset[0].x,
                                loc.y + e.getY() - offset[0].y);
                }
            }
        });
    }

    private JLabel makeFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIConstants.FONT_LABEL_B);
        lbl.setForeground(UIConstants.PRIMARY);
        return lbl;
    }

    private JTextField makeStyledTextField() {
        JTextField tf = new JTextField();
        tf.setFont(UIConstants.FONT_INPUT);
        tf.setPreferredSize(new Dimension(300, UIConstants.INPUT_HEIGHT));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new UIConstants.RoundedBorder(UIConstants.BORDER, UIConstants.CORNER_RADIUS),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        return tf;
    }
}