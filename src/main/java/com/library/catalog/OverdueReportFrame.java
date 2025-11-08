package com.library.catalog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class OverdueReportFrame extends JFrame {
    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton, exportButton;

    public OverdueReportFrame() {
        setTitle("Overdue Report");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Table columns
        String[] columns = {"Loan ID", "User ID", "Book ID", "Issue Date", "Due Date", "Days Overdue", "Fine"};
        tableModel = new DefaultTableModel(columns, 0);
        reportTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(reportTable);
        add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel();
        refreshButton = new JButton("🔄 Refresh");
        exportButton = new JButton("💾 Export to CSV");
        buttonPanel.add(refreshButton);
        buttonPanel.add(exportButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load overdue data
        loadOverdueData();

        // Button actions
        refreshButton.addActionListener(e -> loadOverdueData());
        exportButton.addActionListener(e -> exportToCSV());
    }

    private void loadOverdueData() {
        tableModel.setRowCount(0);
        try (Connection conn = DB.getConnection()) {
            String query = """
                SELECT id, user_id, book_id, issue_date, due_date
                FROM loans
                WHERE return_date IS NULL AND due_date < CURDATE();
            """;

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                int loanId = rs.getInt("id");
                int userId = rs.getInt("user_id");
                int bookId = rs.getInt("book_id");
                LocalDate issueDate = rs.getDate("issue_date").toLocalDate();
                LocalDate dueDate = rs.getDate("due_date").toLocalDate();
                long daysOverdue = ChronoUnit.DAYS.between(dueDate, LocalDate.now());
                double fine = daysOverdue * 5.0;

                tableModel.addRow(new Object[]{
                    loanId, userId, bookId, issueDate, dueDate, daysOverdue, fine
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading overdue report: " + e.getMessage());
        }
    }

    private void exportToCSV() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No data to export!");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Overdue Report");
        fileChooser.setSelectedFile(new java.io.File("OverdueReport.csv"));

        int choice = fileChooser.showSaveDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) return;

        try (FileWriter csvWriter = new FileWriter(fileChooser.getSelectedFile())) {
            // Header
            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                csvWriter.append(tableModel.getColumnName(i));
                if (i < tableModel.getColumnCount() - 1) csvWriter.append(",");
            }
            csvWriter.append("\n");

            // Data rows
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                for (int j = 0; j < tableModel.getColumnCount(); j++) {
                    csvWriter.append(String.valueOf(tableModel.getValueAt(i, j)));
                    if (j < tableModel.getColumnCount() - 1) csvWriter.append(",");
                }
                csvWriter.append("\n");
            }

            JOptionPane.showMessageDialog(this, "Report exported successfully!");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error exporting file: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OverdueReportFrame().setVisible(true));
    }
}
