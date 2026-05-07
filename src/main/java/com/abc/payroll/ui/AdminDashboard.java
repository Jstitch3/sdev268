package com.abc.payroll.ui;

import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;

class AdminDashboard extends JFrame {
    public AdminDashboard(){
        setTitle("Admin Dashboard");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new GridLayout(6, 1));

        JButton empButton = new JButton("Employee Management");
        JButton salaryButton = new JButton("Salary Management");
        JButton payrollButton = new JButton("Calculate Payroll");
        JButton searchButton = new JButton("Search Employees");
        JButton reportButton = new JButton("Reports");
        JButton logoutButton = new JButton("Logout");

        add(empButton);
        add(salaryButton);
        add(payrollButton);
        add(searchButton);
        add(reportButton);
        add(logoutButton);

        empButton.addActionListener(e -> {
            new EmployeeManagementFrame().setVisible(true);
            this.dispose();
        });
        salaryButton.addActionListener(e -> {
            new SalaryManagementFrame().setVisible(true);
            this.dispose();
        });
        payrollButton.addActionListener(e -> {
            new PayrollFrame().setVisible(true);
            this.dispose();
        });
        searchButton.addActionListener(e -> {
            new SearchEmployeesFrame().setVisible(true);
            this.dispose();
        });
        reportButton.addActionListener(e -> {
            new ReportsFrame().setVisible(true);
            this.dispose();
        });
        logoutButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
    }
}