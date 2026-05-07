package com.abc.payroll.ui;

import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;

class EmployeeDashboard extends JFrame {
    public EmployeeDashboard(String username){
        setTitle("Employee Dashboard - " + username);
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new GridLayout(4, 1));

        JButton timeEntryButton = new JButton("Enter Hours");
        JButton ptoButton = new JButton("PTO Request");
        JButton payButton = new JButton("Calculate Paycheck");
        JButton logoutButton = new JButton("Logout");

        add(timeEntryButton);
        add(ptoButton);
        add(payButton);
        add(logoutButton);

        timeEntryButton.addActionListener(e -> {
            new TimeEntryFrame().setVisible(true);
            this.dispose();
        });
        ptoButton.addActionListener(e -> {
            new PTORequestFrame().setVisible(true);
            this.dispose();
        });
        payButton.addActionListener(e -> {
            new CalculatePaycheckFrame().setVisible(true);
            this.dispose();
        });
        logoutButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
    }
}