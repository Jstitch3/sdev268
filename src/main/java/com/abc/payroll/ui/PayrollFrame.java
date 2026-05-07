package com.abc.payroll.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.abc.payroll.config.Database;

public class PayrollFrame extends JFrame {
    private final JTable table;
    private final DefaultTableModel model;

    private final JTextField employeeIdField;
    private final JTextField hoursField;
    private final JTextField payRateField;
    private final JTextField medicalField;
    private final JTextField dependentsField;

    private final JTextArea outputArea;

    public PayrollFrame() {
        setTitle("Calculate Payroll");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        model = new DefaultTableModel(
            new String[]{
                    "Employee ID",
                    "Hours",
                    "Rate",
                    "Gross",
                    "Net"
            },
            0
        );

        table = new JTable(model);

        loadPayrollRecords();

        add(new JScrollPane(table), BorderLayout.CENTER);

        // =====================================
        // FORM
        // =====================================

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));

        employeeIdField = new JTextField();
        hoursField = new JTextField();
        payRateField = new JTextField();
        medicalField = new JTextField();
        dependentsField = new JTextField();

        formPanel.add(new JLabel("Employee ID"));
        formPanel.add(employeeIdField);

        formPanel.add(new JLabel("Hours Worked"));
        formPanel.add(hoursField);

        formPanel.add(new JLabel("Hourly Rate"));
        formPanel.add(payRateField);

        formPanel.add(new JLabel("Medical (Single/Family)"));
        formPanel.add(medicalField);

        formPanel.add(new JLabel("# Dependents"));
        formPanel.add(dependentsField);

        // =====================================
        // BUTTONS
        // =====================================

        JPanel buttonPanel = new JPanel();

        JButton calculateBtn = new JButton("Calculate Payroll");
        JButton clearBtn = new JButton("Clear");

        buttonPanel.add(calculateBtn);
        buttonPanel.add(clearBtn);

        // =====================================
        // OUTPUT
        // =====================================

        outputArea = new JTextArea(12, 40);
        outputArea.setEditable(false);

        JScrollPane outputScroll = new JScrollPane(outputArea);

        JPanel southPanel = new JPanel(new BorderLayout());

        southPanel.add(formPanel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.CENTER);
        southPanel.add(outputScroll, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);

        // =====================================
        // EVENTS
        // =====================================

        calculateBtn.addActionListener(e -> calculatePayroll());

        clearBtn.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> fillFields());
    }

    /**
     * Calculates payroll based on input fields, applies deductions and taxes, saves the record to the database, and displays a summary in the output area.
     */
    private void calculatePayroll() {
        try {
            double hours = Double.parseDouble(hoursField.getText());
            double rate = Double.parseDouble(payRateField.getText());

            String medicalType = medicalField.getText();
            int dependents = Integer.parseInt(dependentsField.getText());

            // =====================================
            // OVERTIME
            // =====================================

            double regularHours = Math.min(hours, 40);
            double overtimeHours = Math.max(hours - 40, 0);

            double grossPay = (regularHours * rate) + (overtimeHours * rate * 1.5);

            // =====================================
            // PRETAX DEDUCTIONS
            // =====================================

            double medicalDeduction = medicalType.equalsIgnoreCase("Family") ? 100 : 50;

            double dependentStipend = dependents * 45;

            double taxableIncome = grossPay - medicalDeduction - dependentStipend;

            // =====================================
            // TAXES
            // =====================================

            double stateTax = taxableIncome * 0.0315;
            double federalTax = taxableIncome * 0.0765;
            double socialSecurity = taxableIncome * 0.062;
            double medicare = taxableIncome * 0.0145;

            double totalTaxes = stateTax + federalTax + socialSecurity + medicare;

            double netPay = taxableIncome - totalTaxes;

            // =====================================
            // SAVE TO DB
            // =====================================

            savePayrollRecord(
                employeeIdField.getText(),
                grossPay,
                netPay,
                stateTax,
                federalTax,
                socialSecurity,
                medicare
            );

            // =====================================
            // OUTPUT
            // =====================================

            outputArea.setText("""
                    PAYROLL SUMMARY
                    ==========================
                    Gross Pay: $%.2f
                    Medical Deduction: $%.2f
                    Dependent Stipend: $%.2f

                    State Tax: $%.2f
                    Federal Tax: $%.2f
                    Social Security: $%.2f
                    Medicare: $%.2f

                    Net Pay: $%.2f
                    """.formatted(
                    grossPay,
                    medicalDeduction,
                    dependentStipend,
                    stateTax,
                    federalTax,
                    socialSecurity,
                    medicare,
                    netPay
            ));

            loadPayrollRecords();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid payroll input.");
        }
    }
    /**
     * Clears all input fields and the output area to reset the form for new payroll calculations.
     */
    private void clearFields() {
        employeeIdField.setText("");
        hoursField.setText("");
        payRateField.setText("");
        medicalField.setText("");
        dependentsField.setText("");
        outputArea.setText("");
    }
    /**
     * Fills the input fields with data from the selected row in the payroll table when a row is selected.
     */
    private void fillFields() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        employeeIdField.setText(model.getValueAt(row, 0).toString());
    }
    /**
     * Loads payroll records from the database and populates the table model.
     */
    private void loadPayrollRecords() {
        model.setRowCount(0);

        String sql = "SELECT employee_id, gross_pay, net_pay FROM payroll";

        try (
            Connection conn = Database.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("employee_id"),
                    "",
                    "",
                    rs.getDouble("gross_pay"),
                    rs.getDouble("net_pay")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error loading payroll records: " + e.getMessage());
        }
    }
    /**
     * Saves a payroll record to the database with the provided details.
     */
    private void savePayrollRecord(
        String employeeId,
        double gross,
        double net,
        double state,
        double federal,
        double social,
        double medicare
    ) {
        String sql = """
            INSERT INTO payroll (
                employee_id,
                gross_pay,
                net_pay,
                state_tax,
                federal_tax,
                social_security,
                medicare
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, employeeId);
            ps.setDouble(2, gross);
            ps.setDouble(3, net);
            ps.setDouble(4, state);
            ps.setDouble(5, federal);
            ps.setDouble(6, social);
            ps.setDouble(7, medicare);

            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error saving payroll: " + e.getMessage());
        }
    }
}