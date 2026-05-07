package com.abc.payroll.ui;

import java.awt.BorderLayout;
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
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.abc.payroll.config.Database;

public class SearchEmployeesFrame extends JFrame {
    private final JTable table;
    private final DefaultTableModel model;

    private JTextField searchField;

    public SearchEmployeesFrame() {
        setTitle("Search Employees");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // =========================================
        // TOP PANEL
        // =========================================

        JPanel topPanel = new JPanel(new BorderLayout());

        searchField = new JTextField();

        JButton searchBtn = new JButton("Search");
        JButton refreshBtn = new JButton("Refresh");

        topPanel.add(new JLabel(" Search Employee: "), BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(searchBtn);
        buttonPanel.add(refreshBtn);

        topPanel.add(buttonPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // =========================================
        // TABLE
        // =========================================

        model = new DefaultTableModel(
            new String[]{
                "Employee ID",
                "First Name",
                "Last Name",
                "Department",
                "Job Title",
                "Status",
                "Pay Type",
                "Email",
                "Address",
                "City",
                "State"
            },
            0
        );

        table = new JTable(model);

        add(new JScrollPane(table), BorderLayout.CENTER);

        loadEmployees();

        // =========================================
        // EVENTS
        // =========================================

        searchBtn.addActionListener(e -> searchEmployees());

        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            loadEmployees();
        });
    }

    /**
     * Loads all employees from the database and populates the table model.
     */
    private void loadEmployees() {
        model.setRowCount(0);

        String sql = """
            SELECT
                employee_id,
                first_name,
                last_name,
                department,
                job_title,
                status,
                pay_type,
                email,
                address,
                city,
                state
            FROM employees
        """;

        try (
            Connection conn = Database.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("employee_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("department"),
                    rs.getString("job_title"),
                    rs.getString("status"),
                    rs.getString("pay_type"),
                    rs.getString("email"),
                    rs.getString("address"),
                    rs.getString("city"),
                    rs.getString("state")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error loading employees: " + e.getMessage());
        }
    }
    /**
     * Performs a search for employees based on the keyword entered in the search field.
     */
    private void searchEmployees() {
        model.setRowCount(0);

        String keyword = searchField.getText().trim();

        String sql = """
            SELECT
                employee_id,
                first_name,
                last_name,
                department,
                job_title,
                status,
                pay_type,
                email,
                address,
                city,
                state
            FROM employees
            WHERE
                employee_id LIKE ?
                OR first_name LIKE ?
                OR last_name LIKE ?
                OR department LIKE ?
                OR job_title LIKE ?
                OR email LIKE ?
        """;

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            String searchPattern = "%" + keyword + "%";

            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            ps.setString(4, searchPattern);
            ps.setString(5, searchPattern);
            ps.setString(6, searchPattern);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("employee_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("department"),
                    rs.getString("job_title"),
                    rs.getString("status"),
                    rs.getString("pay_type"),
                    rs.getString("email"),
                    rs.getString("address"),
                    rs.getString("city"),
                    rs.getString("state")
                });
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No employees found.");
            }

        } catch (SQLException e) {
            System.err.println("Search error: " + e.getMessage());
        }
    }
}