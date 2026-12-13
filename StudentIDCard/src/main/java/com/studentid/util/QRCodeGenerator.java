package com.studentid.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * QRCodeGenerator — Utility class that wraps the ZXing library
 * to produce QR code images as BufferedImage objects.
 *
 * QR content: Full student details.
 */
public class QRCodeGenerator {

    /**
     * Generates a QR code with full student details.
     *
     * @param studentId  student's ID string
     * @param name       student's full name
     * @param branch     student's branch/department
     * @param year       student's year and semester
     * @param dob        student's date of birth
     * @param phone      student's phone number
     * @param size       pixel size (width = height)
     * @return           BufferedImage of the QR code, or a placeholder on failure
     */
    public static BufferedImage generateQRCode(String studentId, String name,
                                                String branch, String year,
                                                String dob, String phone, int size) {
        String content = "ID: "     + studentId  + "\n"
                       + "Name: "   + name       + "\n"
                       + "Branch: " + branch     + "\n"
                       + "Year: "   + year       + "\n"
                       + "DOB: "    + dob        + "\n"
                       + "Phone: "  + phone;
        return generateQRCode(content, size);
    }

    /**
     * Generates a QR code with only ID and name (kept for backward compatibility).
     */
    public static BufferedImage generateQRCode(String studentId, String name, int size) {
        String content = "ID: " + studentId + " | Name: " + name;
        return generateQRCode(content, size);
    }

    /**
     * Generates a QR code for arbitrary text content.
     */
    public static BufferedImage generateQRCode(String content, int size) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.MARGIN, 1);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints);

            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    image.setRGB(x, y, matrix.get(x, y) ? 0x000000 : 0xFFFFFF);
                }
            }
            return image;

        } catch (WriterException e) {
            System.err.println("[QRCodeGenerator] Error: " + e.getMessage());
            return createPlaceholder(size);
        }
    }

    /**
     * Returns a plain grey placeholder when QR generation fails.
     */
    private static BufferedImage createPlaceholder(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(Color.LIGHT_GRAY);
        g2.fillRect(0, 0, size, size);
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(new Font("Segoe UI", Font.BOLD, size / 8));
        g2.drawString("QR", size / 3, size / 2);
        g2.dispose();
        return img;
    }
}
