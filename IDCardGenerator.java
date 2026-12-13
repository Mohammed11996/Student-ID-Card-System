package com.studentid.ui;

import com.studentid.model.Student;
import com.studentid.util.QRCodeGenerator;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;

/**
 * IDCardGenerator — Portrait (vertical) Student ID Card.
 * Layout (top → bottom):
 *   1. Gradient header  — college logo + name
 *   2. Photo section    — centred student photo
 *   3. Name + course    — below photo
 *   4. Detail rows      — ID, Year, DOB, Phone
 *   5. QR code          — centred, with caption
 *   6. Footer strip     — validity text
 */
public class IDCardGenerator extends JFrame {

    private final Student student;
    private IDCardPanel   cardPanel;

    private static final String COLLEGE_NAME    = "Springfield Institute of Technology";
    private static final String COLLEGE_TAGLINE = "Excellence in Education  •  Est. 1985";

    // Portrait CR80 dimensions (54 mm × 85.6 mm → flip width/height)
    // Preview pixel size
    private static final int CARD_W = 330;
    private static final int CARD_H = 520;

    public IDCardGenerator(Student student) {
        this.student = student;
        setTitle("ID Card — " + student.getName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(560, 720);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(480, 640));
        buildUI();
    }

    // ── UI Builder ────────────────────────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.BG_LIGHT);
        setContentPane(root);

        // Header bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.PRIMARY);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel lblTitle = new JLabel("ID Card Generator  —  " + student.getName());
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        header.add(lblTitle, BorderLayout.WEST);

        JLabel lblId = new JLabel(student.getStudentId());
        lblId.setFont(UIConstants.FONT_LABEL);
        lblId.setForeground(new Color(200, 220, 255));
        header.add(lblId, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);

        // Centre: card preview
        cardPanel = new IDCardPanel();

        JPanel previewWrapper = new JPanel(new GridBagLayout());
        previewWrapper.setBackground(new Color(0xDDE4F5));
        previewWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, UIConstants.BORDER),
                new EmptyBorder(20, 20, 14, 20)));

        JPanel previewBox = new JPanel(new BorderLayout(0, 10));
        previewBox.setOpaque(false);

        JLabel lblTag = new JLabel(
                "Navy Blue Portrait  •  CR80  (54 × 85.6 mm)",
                SwingConstants.CENTER);
        lblTag.setFont(UIConstants.FONT_SMALL);
        lblTag.setForeground(UIConstants.TEXT_MUTED);

        previewBox.add(cardPanel, BorderLayout.CENTER);
        previewBox.add(lblTag,    BorderLayout.SOUTH);

        previewWrapper.add(previewBox);
        JScrollPane previewScroll = new JScrollPane(previewWrapper);
        previewScroll.setBorder(null);
        previewScroll.getVerticalScrollBar().setUnitIncrement(16);
        previewScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        previewScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        root.add(previewScroll, BorderLayout.CENTER);

        root.add(buildBottomBar(), BorderLayout.SOUTH);
    }

    // ── Bottom bar ────────────────────────────────────────────────────────────
    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIConstants.BORDER));

        JButton btnClose = UIConstants.createButton("Close", UIConstants.TEXT_MUTED, Color.WHITE);
        btnClose.addActionListener(e -> dispose());
        bar.add(btnClose);

        JButton btnPNG = UIConstants.createButton("Save PNG", UIConstants.SECONDARY, Color.WHITE);
        btnPNG.addActionListener(e -> exportPNG());
        bar.add(btnPNG);

        JButton btnPDF = UIConstants.createButton("Save PDF", new Color(0x880000), Color.WHITE);
        btnPDF.addActionListener(e -> exportPDF());
        bar.add(btnPDF);

        JButton btnPrint = UIConstants.createButton("Print", UIConstants.ACCENT, Color.WHITE);
        btnPrint.setPreferredSize(new Dimension(120, UIConstants.BUTTON_HEIGHT));
        btnPrint.addActionListener(e -> PrintManager.print(this, this::renderCard));
        bar.add(btnPrint);

        return bar;
    }

    // ── Card rendering ────────────────────────────────────────────────────────
    public BufferedImage renderCard(int W, int H) {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,        RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,   RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,           RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING,     RenderingHints.VALUE_COLOR_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,      RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,   RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        drawPortraitCard(g, W, H);
        g.dispose();
        return img;
    }

    // ── Portrait Card Template ────────────────────────────────────────────────
    private void drawPortraitCard(Graphics2D g, int W, int H) {

        // ── White card base ──
        g.setColor(Color.WHITE);
        g.fillRoundRect(0, 0, W, H, 20, 20);

        // ── 1. Gradient header (top ~22% of card) ──
        int headerH = (int)(H * 0.22);
        GradientPaint headerGrad = new GradientPaint(
                0, 0,       UIConstants.PRIMARY_DARK,
                W, headerH, UIConstants.SECONDARY);
        g.setPaint(headerGrad);
        g.fillRoundRect(0, 0, W, headerH + 16, 20, 20);
        g.fillRect(0, headerH, W, 16);   // square off bottom of header

        // College logo circle
        int cr = sf(W, 18);
        int cx = W / 2;
        int cyCirc = (int)(headerH * 0.38);
        g.setColor(new Color(255, 255, 255, 40));
        g.fillOval(cx - cr - 3, cyCirc - cr - 3, (cr + 3) * 2, (cr + 3) * 2);
        g.setColor(UIConstants.ACCENT);
        g.fillOval(cx - cr, cyCirc - cr, cr * 2, cr * 2);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, sf(W, 11)));
        drawCentered(g, "SI", cx, cyCirc + sf(W, 4));

        // College name + tagline
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, sf(W, 9)));
        drawCentered(g, COLLEGE_NAME, cx, cyCirc + cr + sf(W, 12));
        g.setFont(new Font("Segoe UI", Font.PLAIN, sf(W, 6)));
        g.setColor(new Color(200, 220, 255));
        drawCentered(g, COLLEGE_TAGLINE, cx, cyCirc + cr + sf(W, 22));

        // Amber accent line below header
        g.setColor(UIConstants.ACCENT);
        g.setStroke(new BasicStroke(2));
        g.drawLine(W / 6, headerH + 4, 5 * W / 6, headerH + 4);
        g.setStroke(new BasicStroke(1));

        // "STUDENT IDENTITY CARD" label
        g.setColor(UIConstants.ACCENT);
        g.setFont(new Font("Segoe UI", Font.BOLD, sf(W, 6)));
        drawCentered(g, "S T U D E N T   I D E N T I T Y   C A R D",
                cx, headerH + sf(W, 13));

        int cursor = headerH + sf(W, 22);   // running Y cursor

        // ── 2. Photo — centred ──
        int photoW = (int)(W * 0.38);
        int photoH = (int)(photoW * 1.25);
        int photoX = (W - photoW) / 2;
        int photoY = cursor;

        // Shadow
        g.setColor(new Color(0, 0, 0, 28));
        g.fillRoundRect(photoX + 3, photoY + 3, photoW, photoH, 8, 8);
        // Border
        g.setColor(UIConstants.PRIMARY);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(photoX - 2, photoY - 2, photoW + 4, photoH + 4, 8, 8);
        g.setStroke(new BasicStroke(1));
        drawPhoto(g, photoX, photoY, photoW, photoH);

        cursor = photoY + photoH + sf(W, 10);

        // ── 3. Name + Course ──
        g.setColor(UIConstants.PRIMARY);
        g.setFont(new Font("Segoe UI", Font.BOLD, sf(W, 11)));
        drawCentered(g, fitText(g, student.getName(), (int)(W * 0.85)), cx, cursor);
        cursor += sf(W, 12);

        g.setColor(UIConstants.TEXT_MUTED);
        g.setFont(new Font("Segoe UI", Font.PLAIN, sf(W, 8)));
        drawCentered(g, fitText(g, student.getCourse(), (int)(W * 0.85)), cx, cursor);
        cursor += sf(W, 6);

        // Thin divider
        g.setColor(UIConstants.BORDER);
        g.drawLine(W / 6, cursor, 5 * W / 6, cursor);
        cursor += sf(W, 10);

        // ── 4. Detail rows ──
        int margin   = (int)(W * 0.10);
        int colLabel = (int)(W * 0.35);
        int lineH    = sf(W, 10) + 4;

        drawRow(g, "ID No.",  student.getStudentId(), margin, cursor, W, colLabel); cursor += lineH;
        drawRow(g, "Year",    student.getYear(),       margin, cursor, W, colLabel); cursor += lineH;
        drawRow(g, "DOB",     student.getDob(),        margin, cursor, W, colLabel); cursor += lineH;
        drawRow(g, "Phone",   student.getPhone(),      margin, cursor, W, colLabel);
        cursor += lineH + sf(W, 4);

        // ── 5. QR Code — centred ──
        // How much room is left above the footer
        int footerH  = (int)(H * 0.09);
        int available = H - footerH - cursor - sf(W, 14);
        int qSize    = Math.min(available, (int)(W * 0.42));
        qSize = Math.max(qSize, 40);

        int qx = (W - qSize) / 2;
        int qy = cursor + (available - qSize) / 2;

        // QR backing
        g.setColor(Color.WHITE);
        g.fillRoundRect(qx - 4, qy - 4, qSize + 8, qSize + 8, 6, 6);
        g.setColor(new Color(0xCCCCCC));
        g.setStroke(new BasicStroke(1));
        g.drawRoundRect(qx - 4, qy - 4, qSize + 8, qSize + 8, 6, 6);

        // Render at 2× for sharpness
        BufferedImage qr = QRCodeGenerator.generateQRCode(
        student.getStudentId(), student.getName(),
        student.getCourse(), student.getYear(),
        student.getDob(), student.getPhone(), qSize * 2);
g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                   RenderingHints.VALUE_INTERPOLATION_BICUBIC);
g.drawImage(qr, qx, qy, qSize, qSize, null);
g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                   RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

g.setFont(new Font("Segoe UI", Font.PLAIN, sf(W, 6)));
g.setColor(UIConstants.TEXT_MUTED);
drawCentered(g, "Scan to verify", cx, qy + qSize + sf(W, 9));

        // ── 6. Footer strip ──
        GradientPaint footerGrad = new GradientPaint(
                0, H - footerH, UIConstants.PRIMARY_DARK,
                W, H,           UIConstants.SECONDARY);
        g.setPaint(footerGrad);
        g.fillRect(0, H - footerH, W, footerH);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.PLAIN, sf(W, 6)));
        drawCentered(g,
                "Valid: 2024-25  •  If found, return to college",
                cx, H - footerH + footerH / 2 + sf(W, 3));

        // ── Outer border ──
        g.setColor(UIConstants.PRIMARY);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(1, 1, W - 2, H - 2, 20, 20);
        g.setStroke(new BasicStroke(1));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void drawPhoto(Graphics2D g, int x, int y, int w, int h) {
        if (student.hasPhoto()) {
            try {
                BufferedImage img = ImageIO.read(new File(student.getPhotoPath()));
                if (img != null) {
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                       RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g.drawImage(img, x, y, w, h, null);
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                       RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                    return;
                }
            } catch (Exception ignored) {}
        }
        GradientPaint ph = new GradientPaint(x, y,     new Color(0xBBD0F0),
                                             x, y + h, new Color(0x8AAFD8));
        g.setPaint(ph);
        g.fillRect(x, y, w, h);
        g.setColor(new Color(0x4A6FA5));
        g.setFont(new Font("Segoe UI", Font.BOLD, sf(w, 11)));
        drawCentered(g, "PHOTO", x + w / 2, y + h / 2 - sf(w, 8));
        g.setFont(new Font("Segoe UI", Font.PLAIN, sf(w, 7)));
        drawCentered(g, "N/A",   x + w / 2, y + h / 2 + sf(w, 3));
    }

    /**
     * Draws a label : value row.
     * Label is left-aligned at x; value is right-aligned to (W - margin).
     */
    private void drawRow(Graphics2D g, String label, String value,
                          int x, int y, int W, int colLabel) {
        g.setColor(UIConstants.TEXT_MUTED);
        g.setFont(new Font("Segoe UI", Font.PLAIN, sf(W, 7)));
        g.drawString(label + ":", x, y);

        int maxValueW = W - x - colLabel - (int)(W * 0.08);
        g.setColor(UIConstants.PRIMARY);
        g.setFont(new Font("Segoe UI", Font.BOLD, sf(W, 8)));
        String val = fitText(g, value != null ? value : "—", maxValueW);
        // Right-align the value
        FontMetrics fm = g.getFontMetrics();
        int vx = W - (int)(W * 0.10) - fm.stringWidth(val);
        g.drawString(val, Math.max(x + colLabel, vx), y);
    }

    private String fitText(Graphics2D g, String text, int maxPx) {
        if (text == null) return "—";
        FontMetrics fm = g.getFontMetrics();
        if (fm.stringWidth(text) <= maxPx) return text;
        StringBuilder sb = new StringBuilder(text);
        int ellW = fm.stringWidth("…");
        while (sb.length() > 0 && fm.stringWidth(sb.toString()) + ellW > maxPx)
            sb.deleteCharAt(sb.length() - 1);
        return sb.toString() + "…";
    }

    private void drawCentered(Graphics2D g, String text, int cx, int cy) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, cx - fm.stringWidth(text) / 2, cy);
    }

    /** Scale a base font point relative to card width. */
    private int sf(int refW, int basePt) {
        return Math.max(8, basePt * refW / 330);
    }

    // ── Export PNG ────────────────────────────────────────────────────────────
    private void exportPNG() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save ID Card as PNG");
        fc.setSelectedFile(new File("IDCard_" + student.getStudentId() + ".png"));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG Image", "png"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".png"))
            file = new File(file.getAbsolutePath() + ".png");

        try {
            // Portrait at ~300 DPI equivalent: 638 × 1009 px
            BufferedImage img = renderCard(638, 1009);
            ImageIO.write(img, "PNG", file);
            JOptionPane.showMessageDialog(this,
                    "ID Card saved as PNG:\n" + file.getAbsolutePath(),
                    "Exported", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Export error: " + ex.getMessage(),
                    "Export Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Export PDF ────────────────────────────────────────────────────────────
    private void exportPDF() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save ID Card as PDF");
        fc.setSelectedFile(new File("IDCard_" + student.getStudentId() + ".pdf"));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Document", "pdf"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File pdfFile = fc.getSelectedFile();
        if (!pdfFile.getName().toLowerCase().endsWith(".pdf"))
            pdfFile = new File(pdfFile.getAbsolutePath() + ".pdf");

        try {
            // Portrait high-res render
            BufferedImage cardImg = renderCard(638, 1009);

            File tempPNG = File.createTempFile("idcard_", ".png");
            ImageIO.write(cardImg, "PNG", tempPNG);

            // A4 portrait PDF (595 × 842 pts)
            com.itextpdf.text.Document doc = new com.itextpdf.text.Document(
                    new com.itextpdf.text.Rectangle(595, 842));
            com.itextpdf.text.pdf.PdfWriter.getInstance(
                    doc, new java.io.FileOutputStream(pdfFile));
            doc.open();

            com.itextpdf.text.Image pdfImg =
                    com.itextpdf.text.Image.getInstance(tempPNG.getAbsolutePath());
            // Centre on A4: card ≈ 153pt wide × 242pt tall (CR80 portrait in pts)
            float cardPtW = 153f;
            float cardPtH = 242f;
            pdfImg.setAbsolutePosition((595 - cardPtW) / 2, (842 - cardPtH) / 2);
            pdfImg.scaleToFit(cardPtW, cardPtH);
            doc.add(pdfImg);

            doc.addTitle("Student ID Card — " + student.getName());
            doc.addSubject("Generated by Student ID Card System");
            doc.addCreator("Student ID Card System v1.0");
            doc.close();
            tempPNG.deleteOnExit();

            JOptionPane.showMessageDialog(this,
                    "ID Card saved as PDF:\n" + pdfFile.getAbsolutePath(),
                    "Exported", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "PDF export error: " + ex.getMessage()
                    + "\n\nMake sure the iText library is on the classpath.",
                    "Export Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Inner class: live preview panel ──────────────────────────────────────
    class IDCardPanel extends JPanel {

        IDCardPanel() {
            setPreferredSize(new Dimension(CARD_W + 40, CARD_H + 40));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();

            int ox = 20, oy = 20;

            // Drop shadow
            for (int i = 10; i > 0; i--) {
                g2.setColor(new Color(0, 0, 0, 2 + i * 3));
                g2.fillRoundRect(ox + i, oy + i, CARD_W, CARD_H, 20, 20);
            }

            // Render at 2× then scale down
            int scale = 2;
            BufferedImage hiRes = renderCard(CARD_W * scale, CARD_H * scale);

            BufferedImage display = new BufferedImage(CARD_W, CARD_H, BufferedImage.TYPE_INT_RGB);
            Graphics2D dg = display.createGraphics();
            dg.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            dg.setRenderingHint(RenderingHints.KEY_RENDERING,
                                RenderingHints.VALUE_RENDER_QUALITY);
            dg.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            dg.drawImage(hiRes, 0, 0, CARD_W, CARD_H, null);
            dg.dispose();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setClip(new RoundRectangle2D.Double(ox, oy, CARD_W, CARD_H, 20, 20));
            g2.drawImage(display, ox, oy, null);
            g2.setClip(null);
            g2.dispose();
        }
    }
}