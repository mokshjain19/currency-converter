package com.currencyconverter;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point of the Currency Converter application.
 * Configures the system look and feel and starts the Swing UI on the Event Dispatch Thread.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            System.err.println("Could not set system look and feel; using default.");
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
