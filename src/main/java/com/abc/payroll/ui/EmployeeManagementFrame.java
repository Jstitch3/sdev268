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

public class EmployeeManagementFrame extends JFrame {
    private final DefaultTableModel model;
    private final JTable table;

    private final JTextField idField, firstField, lastField, emailField, dobField, genderField, departmentField, titleField, statusField, payField, addressField, cityField, stateField;

    public EmployeeManagementFrame(){
        setTitle("Employee Management");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        
        // =========================
        // TABLE
        // =========================
        model = new DefaultTableModel(new String[]{"ID", "First Name", "Last Name", "Email", "DOB", "Gender", "Department", "Job Title", "Status", "Pay Type"}, 0);

        table = new JTable(model);
        loadEmployees();

        add(new JScrollPane(table), BorderLayout.CENTER);

        
        // =========================
        // FORM
        // =========================
        JPanel form = new JPanel(new GridLayout(11, 2));

        idField = new JTextField();
        firstField = new JTextField();
        lastField = new JTextField();
        emailField = new JTextField();
        dobField = new JTextField();
        genderField = new JTextField();
        departmentField = new JTextField();
        titleField = new JTextField();
        statusField = new JTextField();
        payField = new JTextField();
        addressField = new JTextField();
        cityField = new JTextField();
        stateField = new JTextField();

        form.add(new JLabel("Employee ID"));
        form.add(idField);

        form.add(new JLabel("First Name"));
        form.add(firstField);

        form.add(new JLabel("Last Name"));
        form.add(lastField);
        
        form.add(new JLabel("Email"));
        form.add(emailField);

        form.add(new JLabel("DOB"));
        form.add(dobField);

        form.add(new JLabel("Gender"));
        form.add(genderField);

        form.add(new JLabel("Department"));
        form.add(departmentField);

        form.add(new JLabel("Job Title"));
        form.add(titleField);

        form.add(new JLabel("Status"));
        form.add(statusField);

        form.add(new JLabel("Pay Type"));
        form.add(payField);

        form.add(new JLabel("Address"));
        form.add(addressField);

        form.add(new JLabel("City"));
        form.add(cityField);

        form.add(new JLabel("State"));
        form.add(stateField);

        // ========================
        // BUTTONS
        // ========================
        JButton addButton = new JButton("Add Employee");
        JButton updateButton = new JButton("Update Employee");
        JButton deleteButton = new JButton("Delete Employee");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttonPanel, BorderLayout.SOUTH);

        add(south, BorderLayout.SOUTH);


        // ========================
        // EVENTS
        // ========================
        table.getSelectionModel().addListSelectionListener(e -> fillForm());

        addButton.addActionListener(e -> addEmployee());
        updateButton.addActionListener(e -> updateEmployee());
        deleteButton.addActionListener(e -> deleteEmployee());
    }

    /**
     * Adds a new employee to the database using the values from the form fields, then reloads the employee list.
     */
    private void addEmployee(){
        String sql = "INSERT INTO employees (employee_id, first_name, last_name, email, dob, gender, department, job_title, status, pay_type, address, city, state) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection()){
            PreparedStatement ps = conn.prepareStatement(sql);

            String idText = idField.getText();
            if (!idText.startsWith("E")) {
                idText = "E" + idText;
            }

            String emailText = emailField.getText();
            if (!emailText.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                JOptionPane.showMessageDialog(this, "Invalid email format");
                return;
            }

            String dobText = dobField.getText();
            if (!dobText.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
                JOptionPane.showMessageDialog(this, "DOB must be in YYYY-MM-DD format");
                return;
            }

            String genderText = genderField.getText();
            String[] genders = {"Male", "Female"};
            if (!Arrays.asList(genders).contains(genderText)) {
                JOptionPane.showMessageDialog(this, "Gender must be Male or Female");
                return;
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

            String payText = payField.getText();
            String[] payTypes = {"Hourly", "Salary"};
            if (!Arrays.asList(payTypes).contains(payText)) {
                JOptionPane.showMessageDialog(this, "Pay Type must be Hourly or Salary");
                return;
            }

            ps.setString(1, idText);
            ps.setString(2, firstField.getText());
            ps.setString(3, lastField.getText());
            ps.setString(4, emailText);
            ps.setString(5, dobText);
            ps.setString(6, genderText);
            ps.setString(7, departmentText);
            ps.setString(8, titleText);
            ps.setString(9, statusText);
            ps.setString(10, payText);
            ps.setString(11, addressField.getText());
            ps.setString(12, cityField.getText());
            ps.setString(13, stateField.getText());

            ps.executeUpdate();
            loadEmployees();
        } catch(SQLException e){
            System.err.println("Error adding employee: " + e.getMessage());
        }
    }
    /**
     * Deletes the selected employee from the database using the employee ID from the form field, then reloads the employee list.
     */
    private void deleteEmployee(){
        String sql = "DELETE FROM employees WHERE employee_id = ?";

        try (Connection conn = Database.getConnection()){
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idField.getText());

            ps.executeUpdate();
            loadEmployees();
        } catch(SQLException e){
            System.err.println("Error deleting employee: " + e.getMessage());
        }
    }
    /**
     * Fills the form fields with the data from the selected row in the table. If no row is selected, the method returns without doing anything.
     */
    private void fillForm(){
        int row = table.getSelectedRow();
        if(row == -1) return;

        idField.setText(model.getValueAt(row, 0).toString());
        firstField.setText(model.getValueAt(row, 1).toString());
        lastField.setText(model.getValueAt(row, 2).toString());
        emailField.setText(model.getValueAt(row, 3).toString());
        dobField.setText(model.getValueAt(row, 4).toString());
        genderField.setText(model.getValueAt(row, 5).toString());
        departmentField.setText(model.getValueAt(row, 6).toString());
        titleField.setText(model.getValueAt(row, 7).toString());
        statusField.setText(model.getValueAt(row, 8).toString());
        payField.setText(model.getValueAt(row, 9).toString());
        addressField.setText(model.getValueAt(row, 10).toString());
        cityField.setText(model.getValueAt(row, 11).toString());
        stateField.setText(model.getValueAt(row, 12).toString());
    }
    /**
     * Loads employees from the database and populates the table model.
     */
    private void loadEmployees(){
        model.setRowCount(0);

        String sql = "SELECT * FROM employees";

        try (Connection conn = Database.getConnection()){
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while(rs.next()){
                model.addRow(new Object[]{
                    rs.getString("employee_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("email"),
                    rs.getString("dob"),
                    rs.getString("gender"),
                    rs.getString("department"),
                    rs.getString("job_title"),
                    rs.getString("status"),
                    rs.getString("pay_type"),
                    rs.getString("address"),
                    rs.getString("city"),
                    rs.getString("state")
                });
            }
        } catch(SQLException e){
            System.err.println("Error loading employees: " + e.getMessage());
        }
    }
    /**
     * Updates an existing employee in the database using the values from the form fields, then reloads the employee list.
     */
    private void updateEmployee(){
        String sql = """
            UPDATE employees
            SET employee_id = ?,
                first_name = ?,
                last_name = ?,
                email = ?,
                dob = ?,
                gender = ?,
                department = ?,
                job_title = ?,
                status = ?,
                pay_type = ?
                address = ?
                city = ?
                state = ?
            WHERE employee_id = ?
        """;

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            String idText = idField.getText();
            if (!idText.startsWith("E")) {
                idText = "E" + idText;
            }

            String emailText = emailField.getText();
            if (!emailText.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                JOptionPane.showMessageDialog(this, "Invalid email format");
                return;
            }

            String dobText = dobField.getText();
            if (!dobText.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
                JOptionPane.showMessageDialog(this, "DOB must be in YYYY-MM-DD format");
                return;
            }

            String genderText = genderField.getText();
            String[] genders = {"Male", "Female"};
            if (!Arrays.asList(genders).contains(genderText)) {
                JOptionPane.showMessageDialog(this, "Gender must be Male or Female");
                return;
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

            String payText = payField.getText();
            String[] payTypes = {"Hourly", "Salary"};
            if (!Arrays.asList(payTypes).contains(payText)) {
                JOptionPane.showMessageDialog(this, "Pay Type must be Hourly or Salary");
                return;
            }

            ps.setString(1, idText);
            ps.setString(2, firstField.getText());
            ps.setString(3, lastField.getText());
            ps.setString(4, emailText);
            ps.setString(5, dobText);
            ps.setString(6, genderText);
            ps.setString(7, departmentText);
            ps.setString(8, titleText);
            ps.setString(9, statusText);
            ps.setString(10, payText);
            ps.setString(11, addressField.getText());
            ps.setString(12, cityField.getText());
            ps.setString(13, stateField.getText());

            // WHERE employee_id = ?
            ps.setString(14, idText);

            ps.executeUpdate();
            loadEmployees();

        } catch (SQLException e) {
            System.err.println("Error updating employee: " + e.getMessage());
        }
    }
}