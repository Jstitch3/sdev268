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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.abc.payroll.config.Database;

public class CalculatePaycheckFrame extends JFrame {
    private final JTable table;
    private final DefaultTableModel model;

    private final JTextField employeeIdField;
    private final JTextField grossField;
    private final JTextField medicalField;
    private final JTextField dependentsField;

    private final JTextArea paycheckArea;

    public CalculatePaycheckFrame(){
        setTitle("Calculate Paycheck");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // =====================================
        // TABLE
        // =====================================
        model = new DefaultTableModel(
            new String[]{
                "Payroll ID",
                "Employee ID",
                "Gross Pay",
                "Net Pay"
            },
            0
        );

        table = new JTable(model);

        loadPayroll();

        add(new JScrollPane(table), BorderLayout.CENTER);

        // =====================================
        // FORM
        // =====================================
        JPanel formPanel = new JPanel(
            new GridLayout(4, 2, 5, 5)
        );

        employeeIdField = new JTextField();
        grossField = new JTextField();
        medicalField = new JTextField();
        dependentsField = new JTextField();

        formPanel.add(new JTextArea("Employee ID:"));
        formPanel.add(employeeIdField);

        formPanel.add(new JTextArea("Gross Pay:"));
        formPanel.add(grossField);
        
        formPanel.add(new JTextArea("Medical (Single/Family):"));
        formPanel.add(medicalField);

        formPanel.add(new JTextArea("Dependents:"));
        formPanel.add(dependentsField);

        // =====================================
        // BUTTONS
        // =====================================
        JPanel buttonPanel = new JPanel();

        JButton calculateButton = new JButton("Calculate Paycheck");

        JButton clearButton = new JButton("Clear");

        buttonPanel.add(calculateButton);
        buttonPanel.add(clearButton);

        // =====================================
        // PAYCHECK AREA
        // =====================================
        paycheckArea = new JTextArea(10, 30);
        paycheckArea.setEditable(false);

        JScrollPane paycheckScrollPane = new JScrollPane(paycheckArea);

        JPanel southPanel = new JPanel(new BorderLayout());

        southPanel.add(formPanel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.CENTER);
        southPanel.add(paycheckScrollPane, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);

        // =====================================
        // EVENTS
        // =====================================
        calculateButton.addActionListener(e -> calculatePaycheck());
        clearButton.addActionListener(e -> clearFields());
        table.getSelectionModel().addListSelectionListener(e -> fillFields());
    }

    /**
     * Calculates the paycheck based on the input fields, applies pretax deductions and taxes, and displays a summary in the text area.
     */
    private void calculatePaycheck() {
        try {
            double gross = Double.parseDouble(grossField.getText());

            int dependents = Integer.parseInt(dependentsField.getText());

            String medicalType = medicalField.getText();

            // =====================================
            // PRETAX DEDUCTIONS
            // =====================================

            double medicalDeduction = medicalType.equalsIgnoreCase("Family") ? 100 : 50;

            double dependentStipend = dependents * 45;

            double taxableIncome = gross - medicalDeduction - dependentStipend;

            // =====================================
            // TAXES
            // =====================================

            double stateTax = taxableIncome * 0.0315;
            double federalTax = taxableIncome * 0.0765;
            double socialSecurity = taxableIncome * 0.062;
            double medicare = taxableIncome * 0.0145;
            double totalTaxes = stateTax + federalTax + socialSecurity + medicare;
            double netPay = taxableIncome - totalTaxes;

            savePaycheck(
                employeeIdField.getText(),
                gross,
                netPay,
                stateTax,
                federalTax,
                socialSecurity,
                medicare
            );

            paycheckArea.setText("""
                    PAYCHECK SUMMARY
                    =================================

                    Employee ID: %s

                    Gross Pay: $%.2f

                    Pretax Deductions
                    -------------------------
                    Medical: $%.2f
                    Dependents: $%.2f

                    Taxes
                    -------------------------
                    Indiana State Tax (3.15%%): $%.2f
                    Federal Tax (7.65%%): $%.2f
                    Social Security (6.2%%): $%.2f
                    Medicare (1.45%%): $%.2f

                    Net Pay: $%.2f
                    """.formatted(
                    employeeIdField.getText(),
                    gross,
                    medicalDeduction,
                    dependentStipend,
                    stateTax,
                    federalTax,
                    socialSecurity,
                    medicare,
                    netPay
            ));

            loadPayroll();

            JOptionPane.showMessageDialog(this, "Paycheck calculated successfully.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid paycheck data.");
        }
    }
    /**
     * Clears all input fields and the paycheck summary area to allow for new calculations.
     */
    private void clearFields() {
        employeeIdField.setText("");
        grossField.setText("");
        medicalField.setText("");
        dependentsField.setText("");
        paycheckArea.setText("");
    }
    /**
     * Fills the input fields with data from the selected row in the table for easy editing and recalculation of the paycheck.
     */
    private void fillFields() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        employeeIdField.setText(model.getValueAt(row, 1).toString());

        grossField.setText(model.getValueAt(row, 2).toString());
    }
    /**
     * Loads payroll data from the database and populates the table model.
     */
    private void loadPayroll() {
        model.setRowCount(0);

        String sql = """
            SELECT
                payroll_id,
                employee_id,
                gross_pay,
                net_pay
            FROM payroll
        """;

        try (
            Connection conn = Database.getConnection();

            Statement stmt = conn.createStatement();

            ResultSet rs = stmt.executeQuery(sql)
        ) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("payroll_id"),
                    rs.getString("employee_id"),
                    rs.getDouble("gross_pay"),
                    rs.getDouble("net_pay")
                });
            }
        } catch (SQLException e) {
            System.err.println("Load error: " + e.getMessage());
        }
    }
    /**
     * Saves the calculated paycheck details to the database.
     */
    private void savePaycheck(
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
            System.err.println( "Save paycheck error: " + e.getMessage());
        }
    }
}