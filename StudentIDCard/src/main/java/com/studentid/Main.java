package com.studentid;

import com.studentid.ui.Login;
import javax.swing.*;

/**
 * Main entry point for the Student ID Card Generation System.
 * Sets up look-and-feel and launches the Login screen.
 */
public class Main {

    public static void main(String[] args) {
        // Set System Look and Feel for native appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // Override key UI defaults for consistent theming
            UIManager.put("Button.arc",              10);
            UIManager.put("Component.arc",           10);
            UIManager.put("ProgressBar.arc",         10);
            UIManager.put("TextComponent.arc",       10);
            UIManager.put("ScrollBar.width",         8);
            UIManager.put("ScrollBar.thumbArc",      999);
            UIManager.put("ScrollBar.thumbInsets",   new java.awt.Insets(2, 2, 2, 2));
        } catch (Exception e) {
            // Fall back to default L&F silently
            System.err.println("Could not set system look and feel: " + e.getMessage());
        }

        // Launch UI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            Login loginScreen = new Login();
            loginScreen.setVisible(true);
        });
    }
}
