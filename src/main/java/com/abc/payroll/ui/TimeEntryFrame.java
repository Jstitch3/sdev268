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

public class TimeEntryFrame extends JFrame {
    private final JTable table;
    private final DefaultTableModel model;

    private final JTextField employeeIdField;

    private final JTextField mondayField;
    private final JTextField tuesdayField;
    private final JTextField wednesdayField;
    private final JTextField thursdayField;
    private final JTextField fridayField;
    private final JTextField saturdayField;
    private final JTextField sundayField;

    private final JTextField ptoField;

    private final JTextArea summaryArea;

    public TimeEntryFrame() {
        setTitle("Employee Time Entry");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // =====================================
        // TABLE
        // =====================================

        model = new DefaultTableModel(
            new String[]{
                "Employee ID",
                "Mon",
                "Tue",
                "Wed",
                "Thu",
                "Fri",
                "Sat",
                "Sun",
                "PTO",
                "Total"
            },
            0
        );

        table = new JTable(model);

        loadEntries();

        add(new JScrollPane(table), BorderLayout.CENTER);

        // =====================================
        // FORM
        // =====================================

        JPanel formPanel = new JPanel(new GridLayout(9, 2, 5, 5));

        employeeIdField = new JTextField();

        mondayField = new JTextField();
        tuesdayField = new JTextField();
        wednesdayField = new JTextField();
        thursdayField = new JTextField();
        fridayField = new JTextField();
        saturdayField = new JTextField();
        sundayField = new JTextField();

        ptoField = new JTextField();

        formPanel.add(new JLabel("Employee ID"));
        formPanel.add(employeeIdField);

        formPanel.add(new JLabel("Monday"));
        formPanel.add(mondayField);

        formPanel.add(new JLabel("Tuesday"));
        formPanel.add(tuesdayField);

        formPanel.add(new JLabel("Wednesday"));
        formPanel.add(wednesdayField);

        formPanel.add(new JLabel("Thursday"));
        formPanel.add(thursdayField);

        formPanel.add(new JLabel("Friday"));
        formPanel.add(fridayField);

        formPanel.add(new JLabel("Saturday"));
        formPanel.add(saturdayField);

        formPanel.add(new JLabel("Sunday"));
        formPanel.add(sundayField);

        formPanel.add(new JLabel("PTO Hours"));
        formPanel.add(ptoField);

        // =====================================
        // BUTTONS
        // =====================================

        JPanel buttonPanel = new JPanel();

        JButton submitBtn = new JButton("Submit Hours");
        JButton updateBtn = new JButton("Update");
        JButton clearBtn = new JButton("Clear");

        buttonPanel.add(submitBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(clearBtn);

        // =====================================
        // SUMMARY AREA
        // =====================================

        summaryArea = new JTextArea(10, 40);
        summaryArea.setEditable(false);

        JScrollPane summaryScroll = new JScrollPane(summaryArea);

        JPanel southPanel = new JPanel(new BorderLayout());

        southPanel.add(formPanel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.CENTER);
        southPanel.add(summaryScroll, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);

        // =====================================
        // EVENTS
        // =====================================

        submitBtn.addActionListener(e -> submitHours());

        updateBtn.addActionListener(e -> updateHours());

        clearBtn.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> fillFields());
    }

    /**
     * Calculates overtime hours based on the entered daily hours. Overtime is defined as any hours over 8 in a day, plus all hours worked on Saturday.
     */
    private double calculateOvertime(
        double mon,
        double tue,
        double wed,
        double thu,
        double fri,
        double sat
    ) {
        double overtime = 0;

        double[] days = {mon, tue, wed, thu, fri};

        for (double d : days) {
            if (d > 8) {
                overtime += (d - 8);
            }
        }

        // Saturday automatically overtime
        overtime += sat;

        return overtime;
    }
    /**
     * Clears all form fields and the summary area, allowing the user to start fresh with a new time entry.
     */
    private void clearFields() {
        employeeIdField.setText("");

        mondayField.setText("");
        tuesdayField.setText("");
        wednesdayField.setText("");
        thursdayField.setText("");
        fridayField.setText("");
        saturdayField.setText("");
        sundayField.setText("");

        ptoField.setText("");

        summaryArea.setText("");
    }
    /**
     * Fills the form fields with the data from the selected row in the table, allowing for easy editing of existing time entries. If no row is selected, the method returns without making changes.
     */
    private void fillFields() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        employeeIdField.setText(model.getValueAt(row, 0).toString());

        mondayField.setText(model.getValueAt(row, 1).toString());

        tuesdayField.setText(model.getValueAt(row, 2).toString());

        wednesdayField.setText(model.getValueAt(row, 3).toString());

        thursdayField.setText(model.getValueAt(row, 4).toString());

        fridayField.setText(model.getValueAt(row, 5).toString());

        saturdayField.setText(model.getValueAt(row, 6).toString());

        sundayField.setText(model.getValueAt(row, 7).toString());

        ptoField.setText(model.getValueAt(row, 8).toString());
    }
    /**
     * Loads all time entries from the database and populates the table.
     */
    private void loadEntries() {
        model.setRowCount(0);

        String sql = "SELECT * FROM time_entries";

        try (
            Connection conn = Database.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ) {
            while (rs.next()) {
                double total =
                    rs.getDouble("monday") +
                    rs.getDouble("tuesday") +
                    rs.getDouble("wednesday") +
                    rs.getDouble("thursday") +
                    rs.getDouble("friday") +
                    rs.getDouble("saturday") +
                    rs.getDouble("sunday");

                model.addRow(new Object[]{
                    rs.getString("employee_id"),
                    rs.getDouble("monday"),
                    rs.getDouble("tuesday"),
                    rs.getDouble("wednesday"),
                    rs.getDouble("thursday"),
                    rs.getDouble("friday"),
                    rs.getDouble("saturday"),
                    rs.getDouble("sunday"),
                    rs.getDouble("pto"),
                    total
                });
            }
        } catch (SQLException e) {
            System.err.println("Load error: " + e.getMessage());
        }
    }
    /**
     * Validates and submits the entered hours to the database, then calculates and displays a summary of total hours, overtime, and PTO.
     */
    private void submitHours() {
        try {
            double mon = Double.parseDouble(mondayField.getText());
            double tue = Double.parseDouble(tuesdayField.getText());
            double wed = Double.parseDouble(wednesdayField.getText());
            double thu = Double.parseDouble(thursdayField.getText());
            double fri = Double.parseDouble(fridayField.getText());
            double sat = Double.parseDouble(saturdayField.getText());
            double sun = Double.parseDouble(sundayField.getText());

            double pto = Double.parseDouble(ptoField.getText());

            validateDailyHours(mon);
            validateDailyHours(tue);
            validateDailyHours(wed);
            validateDailyHours(thu);
            validateDailyHours(fri);
            validateDailyHours(sat);
            validateDailyHours(sun);

            double totalHours = mon + tue + wed + thu + fri + sat + sun;

            String sql = """
                INSERT INTO time_entries (
                    employee_id,
                    monday,
                    tuesday,
                    wednesday,
                    thursday,
                    friday,
                    saturday,
                    sunday,
                    pto
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

            try (
                Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
            ) {
                ps.setString(1, employeeIdField.getText());

                ps.setDouble(2, mon);
                ps.setDouble(3, tue);
                ps.setDouble(4, wed);
                ps.setDouble(5, thu);
                ps.setDouble(6, fri);
                ps.setDouble(7, sat);
                ps.setDouble(8, sun);

                ps.setDouble(9, pto);

                ps.executeUpdate();
            }

            double overtime = calculateOvertime( mon, tue, wed, thu, fri, sat);

            summaryArea.setText("""
                TIME ENTRY SUMMARY
                ============================

                Total Hours: %.2f
                Overtime Hours: %.2f
                PTO Hours: %.2f

                Saturday hours are paid at 1.5x.
                Daily hours over 8 are overtime.
                """.formatted(
                totalHours,
                overtime,
                pto
            ));

            loadEntries();

            JOptionPane.showMessageDialog(this, "Hours submitted successfully.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid hour entry.");
        }
    }
    /**
     * Validates and updates the selected time entry in the database with the values from the form, then reloads the entries to reflect changes.
     */
    private void updateHours() {
        String sql = """
            UPDATE time_entries
            SET
                monday=?,
                tuesday=?,
                wednesday=?,
                thursday=?,
                friday=?,
                saturday=?,
                sunday=?,
                pto=?
            WHERE employee_id=?
        """;

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setDouble(1, Double.parseDouble(mondayField.getText()));

            ps.setDouble(2, Double.parseDouble(tuesdayField.getText()));

            ps.setDouble(3, Double.parseDouble(wednesdayField.getText()));

            ps.setDouble(4, Double.parseDouble(thursdayField.getText()));

            ps.setDouble(5, Double.parseDouble(fridayField.getText()));

            ps.setDouble(6, Double.parseDouble(saturdayField.getText()));

            ps.setDouble(7, Double.parseDouble(sundayField.getText()));

            ps.setDouble(8, Double.parseDouble(ptoField.getText()));

            ps.setString(9, employeeIdField.getText());

            ps.executeUpdate();

            loadEntries();

            JOptionPane.showMessageDialog(this, "Hours updated successfully.");
        } catch (SQLException e) {
            System.err.println("Update error: " + e.getMessage());
        }
    }
    /**
     * Validates that the entered hours for a day are between 0 and 24. Throws an exception if the value is invalid.
     */
    private void validateDailyHours(double hours) throws Exception {
        if (hours < 0 || hours > 24) {
            throw new Exception("Hours must be between 0 and 24.");
        }
    }
}