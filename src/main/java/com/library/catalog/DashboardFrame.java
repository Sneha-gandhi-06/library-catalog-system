package com.library.catalog;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {
    public DashboardFrame(String role) {
        setTitle("Library Dashboard (" + role + ")");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 1, 10, 10));

        JLabel label = new JLabel("Welcome, " + role + "!", JLabel.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 18));

        JButton manageBooksBtn = new JButton("📘 Manage Books");
        JButton issueReturnBtn = new JButton("📚 Issue / Return Books");
        JButton overdueReportBtn = new JButton("📄 Overdue Report");

        manageBooksBtn.addActionListener(e -> new BookManagementFrame().setVisible(true));
        issueReturnBtn.addActionListener(e -> new IssueReturnFrame().setVisible(true));
        overdueReportBtn.addActionListener(e -> new OverdueReportFrame().setVisible(true));

        add(label);
        add(manageBooksBtn);
        add(issueReturnBtn);
        add(overdueReportBtn);
    }
}
