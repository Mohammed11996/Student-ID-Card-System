package com.studentid.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.print.*;
import java.util.function.BiFunction;
import javax.swing.*;

/**
 * PrintManager — Handles printing ID cards via the Java Printing API.
 *
 * Usage:
 *   PrintManager.print(parentFrame, (w,h) -> renderCard(w,h));
 */
public class PrintManager {

    /**
     * Opens the system Print dialog and prints the ID card.
     *
     * @param parent     parent JFrame for dialog positioning
     * @param renderer   a function that renders the card at a given (width, height)
     */
    public static void print(JFrame parent,
                              BiFunction<Integer,Integer,BufferedImage> renderer) {
        PrinterJob job = PrinterJob.getPrinterJob();

        // Page format — CR80 card (85.6 × 54 mm) or US letter fallback
        PageFormat pf = job.defaultPage();
        pf.setOrientation(PageFormat.LANDSCAPE);

        // Try to set to CR80 card size in points (1pt = 1/72 inch)
        Paper paper = new Paper();
        double cardW = 243;  // 85.6mm in points ≈ 243
        double cardH = 153;  // 54mm  in points ≈ 153
        paper.setSize(cardW, cardH);
        paper.setImageableArea(0, 0, cardW, cardH);
        pf.setPaper(paper);

        job.setJobName("ID Card — Student");

        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;

            Graphics2D g2d = (Graphics2D) graphics;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                  RenderingHints.VALUE_ANTIALIAS_ON);

            int imgW = (int) pageFormat.getImageableWidth();
            int imgH = (int) pageFormat.getImageableHeight();

            if (imgW <= 0 || imgH <= 0) { imgW = 600; imgH = 380; }

            g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

            // Render card at print resolution
            BufferedImage card = renderer.apply(imgW * 2, imgH * 2);

            // Scale down to fit imageable area
            g2d.scale(0.5, 0.5);
            g2d.drawImage(card, 0, 0, null);

            return Printable.PAGE_EXISTS;
        }, pf);

        if (job.printDialog()) {
            try {
                job.print();
                JOptionPane.showMessageDialog(parent,
                        "✅ ID Card sent to printer successfully!",
                        "Print Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(parent,
                        "Print error: " + ex.getMessage(),
                        "Print Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
