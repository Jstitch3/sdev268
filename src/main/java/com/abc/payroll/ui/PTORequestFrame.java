package com.abc.payroll.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.JButton;
import javax.swing.JComboBox;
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

public class PTORequestFrame extends JFrame {
    private final JTable table;
    private final DefaultTableModel model;

    private final JTextField employeeIdField;
    private final JTextField startDateField;
    private final JTextField endDateField;
    private final JTextArea reasonArea;

    private final JComboBox<String> statusBox;

    public PTORequestFrame() {
        setTitle("PTO Request");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // =====================================
        // TABLE
        // =====================================

        model = new DefaultTableModel(
            new String[]{
                "Request ID",
                "Employee ID",
                "Start Date",
                "End Date",
                "Reason",
                "Status"
            },
            0
        );

        table = new JTable(model);

        loadRequests();

        add(new JScrollPane(table), BorderLayout.CENTER);

        // =====================================
        // FORM PANEL
        // =====================================

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));

        employeeIdField = new JTextField();

        startDateField = new JTextField();
        endDateField = new JTextField();

        reasonArea = new JTextArea(3, 20);

        statusBox = new JComboBox<>(
            new String[]{
                "Pending",
                "Approved",
                "Denied"
            }
        );

        formPanel.add(new JLabel("Employee ID"));
        formPanel.add(employeeIdField);

        formPanel.add(new JLabel("Start Date (YYYY-MM-DD)"));
        formPanel.add(startDateField);

        formPanel.add(new JLabel("End Date (YYYY-MM-DD)"));
        formPanel.add(endDateField);

        formPanel.add(new JLabel("Reason"));
        formPanel.add(new JScrollPane(reasonArea));

        formPanel.add(new JLabel("Status"));
        formPanel.add(statusBox);

        // =====================================
        // BUTTONS
        // =====================================

        JPanel buttonPanel = new JPanel();

        JButton submitBtn = new JButton("Submit Request");
        JButton updateBtn = new JButton("Update Status");
        JButton deleteBtn = new JButton("Delete Request");
        JButton clearBtn = new JButton("Clear");

        buttonPanel.add(submitBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);

        JPanel southPanel = new JPanel(new BorderLayout());

        southPanel.add(formPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);

        // =====================================
        // EVENTS
        // =====================================

        submitBtn.addActionListener(e -> submitRequest());

        updateBtn.addActionListener(e -> updateRequest());

        deleteBtn.addActionListener(e -> deleteRequest());

        clearBtn.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> fillFields());
    }

    /**
     * Clears all input fields and resets the status combo box to its default value.
     */
    private void clearFields() {
        employeeIdField.setText("");
        startDateField.setText("");
        endDateField.setText("");
        reasonArea.setText("");
        
        statusBox.setSelectedIndex(0);
    }
    /**
     * Deletes the selected PTO request from the database. Validates that a request is selected and refreshes the table after deletion.
     */
    private void deleteRequest() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a request first.");
            return;
        }

        int requestId = Integer.parseInt(model.getValueAt(row, 0).toString());

        String sql = """
            DELETE FROM pto_requests
            WHERE request_id=?
        """;

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, requestId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Request deleted.");

            loadRequests();

            clearFields();
        } catch (SQLException e) {
            System.err.println("Delete error: " + e.getMessage());
        }
    }
    /**
     * Fills the input fields with data from the selected row in the table. Validates that a row is selected before attempting to populate the fields.
     */
    private void fillFields() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        employeeIdField.setText(model.getValueAt(row, 1).toString());
        startDateField.setText(model.getValueAt(row, 2).toString());
        endDateField.setText(model.getValueAt(row, 3).toString());
        reasonArea.setText(model.getValueAt(row, 4).toString());
        statusBox.setSelectedItem(model.getValueAt(row, 5).toString());
    }
    /**
     * Loads all PTO requests from the database and populates the table model.
     */
    private void loadRequests() {
        model.setRowCount(0);

        String sql = "SELECT * FROM pto_requests";

        try (
            Connection conn = Database.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("request_id"),
                    rs.getString("employee_id"),
                    rs.getString("start_date"),
                    rs.getString("end_date"),
                    rs.getString("reason"),
                    rs.getString("status")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error loading PTO requests: " + e.getMessage());
        }
    }
    /**
     * Validates input fields and submits a new PTO request to the database. Displays error messages for invalid input and refreshes the table upon successful submission.
     */
    private void submitRequest() {
        String start = startDateField.getText();
        String end = endDateField.getText();

        if (!start.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            JOptionPane.showMessageDialog(this, "Start date must be YYYY-MM-DD");
            return;
        }
        if (!end.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            JOptionPane.showMessageDialog(this, "End date must be YYYY-MM-DD");
            return;
        }

        String sql = """
            INSERT INTO pto_requests (
                employee_id,
                start_date,
                end_date,
                reason,
                status
            )
            VALUES (?, ?, ?, ?, ?)
        """;

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, employeeIdField.getText());
            ps.setString(2, start);
            ps.setString(3, end);
            ps.setString(4, reasonArea.getText());
            ps.setString(5, "Pending");

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "PTO request submitted.");

            loadRequests();

            clearFields();
        } catch (SQLException e) {
            System.err.println("Submit error: " + e.getMessage());
        }
    }
    /**
     * Updates the status of the selected PTO request in the database based on the value selected in the status combo box. Validates that a request is selected and refreshes the table after updating.
     */
    private void updateRequest() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a request first.");
            return;
        }

        int requestId = Integer.parseInt(model.getValueAt(row, 0).toString());

        String sql = """
            UPDATE pto_requests
            SET status=?
            WHERE request_id=?
        """;

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, statusBox.getSelectedItem().toString());
            ps.setInt(2, requestId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Request updated.");

            loadRequests();
        } catch (SQLException e) {
            System.err.println("Update error: " + e.getMessage());
        }
    }
}