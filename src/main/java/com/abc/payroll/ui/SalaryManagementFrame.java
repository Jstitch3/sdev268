package com.abc.payroll.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.abc.payroll.config.Database;

public class SalaryManagementFrame extends JFrame {
    private final JTable table;
    private final DefaultTableModel model;

    private final JTextField employeeIdField;
    private final JTextField departmentField;
    private final JTextField titleField;
    private final JTextField nameField;
    private final JTextField statusField;
    private final JTextField hireDateField;
    private final JTextField salaryTypeField;
    private final JTextField baseSalaryField;
    private final JTextField medicalField;
    private final JTextField dependentsField;

    public SalaryManagementFrame() {
        setTitle("Salary Management");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // =========================================
        // TABLE
        // =========================================

        model = new DefaultTableModel(
            new String[]{
                "Employee ID",
                "Department",
                "Job Title",
                "Name",
                "Status",
                "Hire Date",
                "Salary Type",
                "Base Salary",
                "Medical",
                "Dependents"
            },
            0
        );

        table = new JTable(model);

        loadSalaryData();

        add(new JScrollPane(table), BorderLayout.CENTER);

        // =========================================
        // FORM PANEL
        // =========================================

        JPanel formPanel = new JPanel(new GridLayout(10, 2, 5, 5));

        employeeIdField = new JTextField();
        departmentField = new JTextField();
        titleField = new JTextField();
        nameField = new JTextField();
        statusField = new JTextField();
        hireDateField = new JTextField();
        salaryTypeField = new JTextField();
        baseSalaryField = new JTextField();
        medicalField = new JTextField();
        dependentsField = new JTextField();

        formPanel.add(new JLabel("Employee ID"));
        formPanel.add(employeeIdField);

        formPanel.add(new JLabel("Department"));
        formPanel.add(departmentField);

        formPanel.add(new JLabel("Job Title"));
        formPanel.add(titleField);

        formPanel.add(new JLabel("Employee Name"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Status"));
        formPanel.add(statusField);

        formPanel.add(new JLabel("Hire Date"));
        formPanel.add(hireDateField);

        formPanel.add(new JLabel("Salary Type"));
        formPanel.add(salaryTypeField);

        formPanel.add(new JLabel("Base Salary"));
        formPanel.add(baseSalaryField);

        formPanel.add(new JLabel("Medical"));
        formPanel.add(medicalField);

        formPanel.add(new JLabel("# Dependents"));
        formPanel.add(dependentsField);

        // =========================================
        // BUTTONS
        // =========================================

        JPanel buttonPanel = new JPanel();

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        JPanel southPanel = new JPanel(new BorderLayout());

        southPanel.add(formPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);

        // =========================================
        // EVENTS
        // =========================================

        addButton.addActionListener(e -> addSalaryRecord());
        updateButton.addActionListener(e -> updateSalaryRecord());
        deleteButton.addActionListener(e -> deleteSalaryRecord());
        clearButton.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> fillFields());
    }

    /**
     * Adds a new salary record to the database using the values from the form fields.
     */
    private void addSalaryRecord() {
        String sql = """
            INSERT INTO salary (
                employee_id,
                department,
                job_title,
                employee_name,
                status,
                hire_date,
                salary_type,
                base_salary,
                medical,
                dependents
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            String idText = employeeIdField.getText();
            if (!idText.startsWith("E")) {
                idText = "E" + idText;
            }

            String departmentText = departmentField.getText();
            String[] departments = {"HR", "IT", "Sales", "Marketing", "Finance", "Operations"};
            if (!Arrays.asList(departments).contains(departmentText)) {
                JOptionPane.showMessageDialog(this, "Department must be one of: " + String.join(", ", departments));
                return;
            }

            String titleText = titleField.getText();
            String[] titles = {"Manager", "Developer", "Analyst", "Support", "Supervisor", "Representative", "Recruiter", "Clerk", "Coordinator", "Assistant"};
            if (!Arrays.asList(titles).contains(titleText)) {
                JOptionPane.showMessageDialog(this, "Job Title must be one of: " + String.join(", ", titles));
                return;
            }

            String statusText = statusField.getText();
            String[] statuses = {"Active", "Inactive"};
            if (!Arrays.asList(statuses).contains(statusText)) {
                JOptionPane.showMessageDialog(this, "Status must be Active or Inactive");
                return;
            }

            String hireDateText = hireDateField.getText();
            if (!hireDateText.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
                JOptionPane.showMessageDialog(this, "Hire Date must be in YYYY-MM-DD format");
                return;
            }

            String salaryText = salaryTypeField.getText();
            String[] salaryTypes = {"Hourly", "Salary"};
            if (!Arrays.asList(salaryTypes).contains(salaryText)) {
                JOptionPane.showMessageDialog(this, "Salary Type must be Hourly or Salary");
                return;
            }

            String medicalText = medicalField.getText();
            String[] medicalTypes = {"Single", "Family"};
            if (!Arrays.asList(medicalTypes).contains(medicalText)) {
                JOptionPane.showMessageDialog(this, "Medical must be Single or Family");
                return;
            }

            ps.setString(1, idText);
            ps.setString(2, departmentText);
            ps.setString(3, titleText);
            ps.setString(4, nameField.getText());
            ps.setString(5, statusText);
            ps.setString(6, hireDateText);
            ps.setString(7, salaryText);
            ps.setDouble(8, Double.parseDouble(baseSalaryField.getText()));
            ps.setString(9, medicalText);
            ps.setInt(10, Integer.parseInt(dependentsField.getText()));

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Salary record added.");

            loadSalaryData();
            clearFields();

        } catch (SQLException e) {
            System.err.println("Error adding salary record: " + e.getMessage());
        }
    }
    /**
     * Clears all the form fields to allow for new input after adding or updating a salary record.
     */
    private void clearFields() {
        employeeIdField.setText("");
        departmentField.setText("");
        titleField.setText("");
        nameField.setText("");
        statusField.setText("");
        hireDateField.setText("");
        salaryTypeField.setText("");
        baseSalaryField.setText("");
        medicalField.setText("");
        dependentsField.setText("");
    }
    /**
     * Deletes a salary record from the database based on the employee ID entered in the form field.
     */
    private void deleteSalaryRecord() {
        String sql = "DELETE FROM salary WHERE employee_id=?";

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, employeeIdField.getText());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Salary record deleted.");

            loadSalaryData();
            clearFields();

        } catch (SQLException e) {
            System.err.println("Error deleting salary record: " + e.getMessage());
        }
    }
    /**
     * Fills the form fields with the data from the selected row in the table when a row is selected.
     */
    private void fillFields() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        employeeIdField.setText(model.getValueAt(row, 0).toString());
        departmentField.setText(model.getValueAt(row, 1).toString());
        titleField.setText(model.getValueAt(row, 2).toString());
        nameField.setText(model.getValueAt(row, 3).toString());
        statusField.setText(model.getValueAt(row, 4).toString());
        hireDateField.setText(model.getValueAt(row, 5).toString());
        salaryTypeField.setText(model.getValueAt(row, 6).toString());
        baseSalaryField.setText(model.getValueAt(row, 7).toString());
        medicalField.setText(model.getValueAt(row, 8).toString());
        dependentsField.setText(model.getValueAt(row, 9).toString());
    }
    /**
     * Loads salary data from the database and populates the table model.
     */
    private void loadSalaryData() {
        model.setRowCount(0);

        String sql = "SELECT * FROM salary";

        try (
            Connection conn = Database.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("employee_id"),
                    rs.getString("department"),
                    rs.getString("job_title"),
                    rs.getString("employee_name"),
                    rs.getString("status"),
                    rs.getString("hire_date"),
                    rs.getString("salary_type"),
                    rs.getDouble("base_salary"),
                    rs.getString("medical"),
                    rs.getInt("dependents")
                });
            }

        } catch (SQLException e) {
            System.err.println("Error loading salary data: " + e.getMessage());
        }
    }
    /**
     * Updates an existing salary record in the database based on the employee ID and the values from the form fields.
     */
    private void updateSalaryRecord() {
        String sql = """
            UPDATE salary
            SET department=?,
                job_title=?,
                employee_name=?,
                status=?,
                hire_date=?,
                salary_type=?,
                base_salary=?,
                medical=?,
                dependents=?
            WHERE employee_id=?
        """;

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            String idText = employeeIdField.getText();
            if (!idText.startsWith("E")) {
                idText = "E" + idText;
            }

            String departmentText = departmentField.getText();
            String[] departments = {"HR", "IT", "Sales", "Marketing", "Finance", "Operations"};
            if (!Arrays.asList(departments).contains(departmentText)) {
                JOptionPane.showMessageDialog(this, "Department must be one of: " + String.join(", ", departments));
                return;
            }

            String titleText = titleField.getText();
            String[] titles = {"Manager", "Developer", "Analyst", "Support", "Supervisor", "Representative", "Recruiter", "Clerk", "Coordinator", "Assistant"};
            if (!Arrays.asList(titles).contains(titleText)) {
                JOptionPane.showMessageDialog(this, "Job Title must be one of: " + String.join(", ", titles));
                return;
            }

            String statusText = statusField.getText();
            String[] statuses = {"Active", "Inactive"};
            if (!Arrays.asList(statuses).contains(statusText)) {
                JOptionPane.showMessageDialog(this, "Status must be Active or Inactive");
                return;
            }

            String hireDateText = hireDateField.getText();
            if (!hireDateText.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
                JOptionPane.showMessageDialog(this, "Hire Date must be in YYYY-MM-DD format");
                return;
            }

            String salaryText = salaryTypeField.getText();
            String[] salaryTypes = {"Hourly", "Salary"};
            if (!Arrays.asList(salaryTypes).contains(salaryText)) {
                JOptionPane.showMessageDialog(this, "Salary Type must be Hourly or Salary");
                return;
            }

            String medicalText = medicalField.getText();
            String[] medicalTypes = {"Single", "Family"};
            if (!Arrays.asList(medicalTypes).contains(medicalText)) {
                JOptionPane.showMessageDialog(this, "Medical must be Single or Family");
                return;
            }

            ps.setString(1, idText);
            ps.setString(2, departmentText);
            ps.setString(3, titleText);
            ps.setString(4, nameField.getText());
            ps.setString(5, statusText);
            ps.setString(6, hireDateText);
            ps.setString(7, salaryText);
            ps.setDouble(8, Double.parseDouble(baseSalaryField.getText()));
            ps.setString(9, medicalText);
            ps.setInt(10, Integer.parseInt(dependentsField.getText()));

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Salary record updated.");

            loadSalaryData();

        } catch (SQLException e) {
            System.err.println("Error updating salary record: " + e.getMessage());
        }
    }
}