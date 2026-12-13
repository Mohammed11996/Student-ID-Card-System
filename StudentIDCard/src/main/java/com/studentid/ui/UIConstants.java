package com.studentid.ui;

import java.awt.*;

/**
 * UIConstants — Centralised design tokens for the Student ID Card System.
 * All colours, fonts, and padding values are defined here so that
 * every screen shares a consistent look-and-feel.
 */
public final class UIConstants {

    private UIConstants() {} // utility class

    // ── Colour Palette ────────────────────────────────────────────────────────

    /** Deep navy — primary brand colour */
    public static final Color PRIMARY        = new Color(0x1A237E);
    /** Slightly lighter navy — hover / active state */
    public static final Color PRIMARY_DARK   = new Color(0x0D1557);
    /** Vibrant blue — secondary accent */
    public static final Color SECONDARY      = new Color(0x1565C0);
    /** Amber — call-to-action buttons, highlights */
    public static final Color ACCENT         = new Color(0xFF6F00);
    /** Lighter amber hover */
    public static final Color ACCENT_DARK    = new Color(0xE65100);
    /** Success green */
    public static final Color SUCCESS        = new Color(0x2E7D32);
    /** Danger / delete red */
    public static final Color DANGER         = new Color(0xC62828);
    /** Muted text */
    public static final Color TEXT_MUTED     = new Color(0x757575);
    /** Light page background */
    public static final Color BG_LIGHT       = new Color(0xF0F4FF);
    /** Pure white — card surfaces */
    public static final Color WHITE          = Color.WHITE;
    /** Divider / border */
    public static final Color BORDER         = new Color(0xDDE3F0);
    /** Table alternating row colour */
    public static final Color ROW_ALT        = new Color(0xF5F8FF);
    /** Selected row */
    public static final Color ROW_SELECTED   = new Color(0xBBDEFB);

    // ── Fonts ─────────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE     = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_SUBTITLE  = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font FONT_LABEL     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_LABEL_B   = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_SMALL     = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_INPUT     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BUTTON    = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_TABLE_H   = new Font("Segoe UI", Font.BOLD,  12);

    // ── Dimensions ────────────────────────────────────────────────────────────
    public static final int PADDING         = 20;
    public static final int INPUT_HEIGHT    = 38;
    public static final int BUTTON_HEIGHT   = 38;
    public static final int CORNER_RADIUS   = 10;

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Creates a styled rounded button with hover effects.
     *
     * @param text  button label
     * @param bg    background colour
     * @param fg    foreground (text) colour
     */
    public static javax.swing.JButton createButton(String text, Color bg, Color fg) {
        javax.swing.JButton btn = new javax.swing.JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                Color draw = getModel().isPressed()   ? bg.darker()
                           : getModel().isRollover()  ? bg.brighter()
                           : bg;
                g2.setColor(draw);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER_RADIUS, CORNER_RADIUS);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BUTTON);
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setPreferredSize(new Dimension(140, BUTTON_HEIGHT));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * Creates a styled text field with rounded border.
     */
    public static javax.swing.JTextField createTextField() {
        javax.swing.JTextField tf = new javax.swing.JTextField();
        tf.setFont(FONT_INPUT);
        tf.setPreferredSize(new Dimension(200, INPUT_HEIGHT));
        tf.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, CORNER_RADIUS),
                javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        return tf;
    }

    /**
     * Creates a styled label.
     */
    public static javax.swing.JLabel createLabel(String text) {
        javax.swing.JLabel lbl = new javax.swing.JLabel(text);
        lbl.setFont(FONT_LABEL_B);
        lbl.setForeground(PRIMARY);
        return lbl;
    }

    // ── Inner: RoundedBorder ──────────────────────────────────────────────────
    public static class RoundedBorder implements javax.swing.border.Border {
        private final Color color;
        private final int   radius;

        public RoundedBorder(Color color, int radius) {
            this.color  = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override public Insets getBorderInsets(Component c) { return new Insets(4, 10, 4, 10); }
        @Override public boolean isBorderOpaque()             { return false; }
    }
}
