package com.library.catalog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class IssueReturnFrame extends JFrame {
    private JTable loanTable;
    private DefaultTableModel tableModel;
    private JTextField userIdField, bookIdField;
    private JButton issueButton, returnButton, refreshButton;

    public IssueReturnFrame() {
        setTitle("Issue & Return Books");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Table setup
        String[] cols = {"Loan ID", "User ID", "Book ID", "Issue Date", "Due Date", "Return Date", "Fine"};
        tableModel = new DefaultTableModel(cols, 0);
        loanTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(loanTable);
        add(scrollPane, BorderLayout.CENTER);

        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        userIdField = new JTextField();
        bookIdField = new JTextField();
        issueButton = new JButton("Issue Book");
        returnButton = new JButton("Return Book");
        refreshButton = new JButton("Refresh");

        formPanel.add(new JLabel("User ID:"));
        formPanel.add(new JLabel("Book ID:"));
        formPanel.add(new JLabel("")); // empty space

        formPanel.add(userIdField);
        formPanel.add(bookIdField);
        formPanel.add(issueButton);

        add(formPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(returnButton);
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load loans initially
        loadLoans();

        // Actions
        issueButton.addActionListener(e -> issueBook());
        returnButton.addActionListener(e -> returnBook());
        refreshButton.addActionListener(e -> loadLoans());
    }

    private void loadLoans() {
        tableModel.setRowCount(0);
        try (Connection conn = DB.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM loans");
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getInt("book_id"),
                    rs.getDate("issue_date"),
                    rs.getDate("due_date"),
                    rs.getDate("return_date"),
                    rs.getDouble("fine")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading loans: " + e.getMessage());
        }
    }

    private void issueBook() {
        String userId = userIdField.getText();
        String bookId = bookIdField.getText();

        if (userId.isEmpty() || bookId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both User ID and Book ID!");
            return;
        }

        try (Connection conn = DB.getConnection()) {
            // Check if book is available
            PreparedStatement checkQty = conn.prepareStatement("SELECT quantity FROM books WHERE id=?");
            checkQty.setInt(1, Integer.parseInt(bookId));
            ResultSet rs = checkQty.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "Book not found!");
                return;
            }

            int qty = rs.getInt("quantity");
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Book is out of stock!");
                return;
            }

            // Issue logic
            LocalDate issueDate = LocalDate.now();
            LocalDate dueDate = issueDate.plusDays(14); // 14-day default

            String sql = "INSERT INTO loans (user_id, book_id, issue_date, due_date) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(userId));
            ps.setInt(2, Integer.parseInt(bookId));
            ps.setDate(3, Date.valueOf(issueDate));
            ps.setDate(4, Date.valueOf(dueDate));
            ps.executeUpdate();

            // Decrease book quantity
            PreparedStatement updateBook = conn.prepareStatement("UPDATE books SET quantity=quantity-1 WHERE id=?");
            updateBook.setInt(1, Integer.parseInt(bookId));
            updateBook.executeUpdate();

            JOptionPane.showMessageDialog(this, "Book issued successfully!");
            loadLoans();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error issuing book: " + e.getMessage());
        }
    }

    private void returnBook() {
        int row = loanTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a loan record to return!");
            return;
        }

        int loanId = (int) tableModel.getValueAt(row, 0);
        int bookId = (int) tableModel.getValueAt(row, 2);
        Date dueDate = (Date) tableModel.getValueAt(row, 4);

        LocalDate today = LocalDate.now();
        LocalDate due = dueDate.toLocalDate();
        long overdueDays = ChronoUnit.DAYS.between(due, today);
        double fine = overdueDays > 0 ? overdueDays * 5.0 : 0.0;

        try (Connection conn = DB.getConnection()) {
            // Update loan record
            String sql = "UPDATE loans SET return_date=?, fine=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDate(1, Date.valueOf(today));
            ps.setDouble(2, fine);
            ps.setInt(3, loanId);
            ps.executeUpdate();

            // Increase book quantity back
            PreparedStatement updateBook = conn.prepareStatement("UPDATE books SET quantity=quantity+1 WHERE id=?");
            updateBook.setInt(1, bookId);
            updateBook.executeUpdate();

            JOptionPane.showMessageDialog(this, fine > 0
                    ? "Book returned. Fine: ₹" + fine
                    : "Book returned successfully!");
            loadLoans();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error returning book: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new IssueReturnFrame().setVisible(true));
    }
}
