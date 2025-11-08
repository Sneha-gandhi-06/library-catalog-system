package com.library.catalog;

import javax.swing.*;
import com.formdev.flatlaf.FlatLightLaf;

public class App {
    public static void main(String[] args) {
        // Try to connect to MySQL
        try (var conn = DB.getConnection()) {
            System.out.println("✅ Connected to MySQL successfully!");
        } catch (Exception e) {
            System.out.println("❌ Database connection failed: " + e.getMessage());
        }

        // GUI window
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Library Catalog System");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(600, 400);
            frame.setLocationRelativeTo(null);
            JLabel label = new JLabel("Welcome to the Library Catalog System!", SwingConstants.CENTER);
            frame.add(label);
            frame.setVisible(true);
        });
    }
}
