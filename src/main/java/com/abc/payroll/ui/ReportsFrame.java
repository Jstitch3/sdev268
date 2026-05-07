package com.abc.payroll.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

import com.abc.payroll.config.Database;

public class ReportsFrame extends JFrame {
    private final JTable table;
    private final DefaultTableModel model;

    private final JTextArea reportArea;

    public ReportsFrame() {
        setTitle("Payroll Reports");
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
                "Net Pay",
                "State Tax",
                "Federal Tax",
                "Social Security",
                "Medicare"
            },
            0
        );

        table = new JTable(model);

        loadReports();

        add(new JScrollPane(table), BorderLayout.CENTER);

        // =====================================
        // RIGHT PANEL
        // =====================================

        JPanel rightPanel = new JPanel(new BorderLayout());

        reportArea = new JTextArea();
        reportArea.setEditable(false);

        JScrollPane reportScroll = new JScrollPane(reportArea);

        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 5, 5));

        JButton refreshBtn = new JButton("Refresh");
        JButton summaryBtn = new JButton("Generate Summary");
        JButton exportBtn = new JButton("Export Report");

        buttonPanel.add(refreshBtn);
        buttonPanel.add(summaryBtn);
        buttonPanel.add(exportBtn);

        rightPanel.add(buttonPanel, BorderLayout.NORTH);
        rightPanel.add(reportScroll, BorderLayout.CENTER);

        add(rightPanel, BorderLayout.EAST);

        // =====================================
        // EVENTS
        // =====================================

        refreshBtn.addActionListener(e -> loadReports());

        summaryBtn.addActionListener(e -> generateSummary());

        exportBtn.addActionListener(e -> exportReport());

        table.getSelectionModel().addListSelectionListener(e -> showSelectedPayroll());
    }

    /**
     * Allows the user to export the currently displayed payroll report to a text file. The user can choose the save location and filename through a file chooser dialog. The exported report includes all payroll records with their details formatted for readability.
     */
    private void exportReport() {
        JFileChooser chooser = new JFileChooser();

        chooser.setSelectedFile(new File("payroll_report.txt"));

        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("ABC COMPANY PAYROLL REPORT");
            writer.println("======================================");
            writer.println();

            for (int i = 0; i < model.getRowCount(); i++) {
                writer.println("Payroll ID: " + model.getValueAt(i, 0));
                writer.println("Employee ID: " + model.getValueAt(i, 1));
                writer.println("Gross Pay: $" + model.getValueAt(i, 2));
                writer.println("Net Pay: $" + model.getValueAt(i, 3));
                writer.println("--------------------------------------");
            }

            JOptionPane.showMessageDialog(this, "Report exported successfully.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Export failed.");
        }
    }
    /**
     * Generates a summary report of all payroll records, including totals for gross pay, net pay, and taxes.
     */
    private void generateSummary() {
        String sql = """
            SELECT
                COUNT(*) AS total_records,
                SUM(gross_pay) AS total_gross,
                SUM(net_pay) AS total_net,
                SUM(state_tax) AS total_state,
                SUM(federal_tax) AS total_federal
            FROM payroll
        """;

        try (
            Connection conn = Database.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ) {
            if (rs.next()) {
                reportArea.setText("""
                    PAYROLL SUMMARY REPORT
                    ===============================

                    Total Payroll Records: %d

                    Total Gross Pay: $%.2f
                    Total Net Pay: $%.2f

                    Total State Tax: $%.2f
                    Total Federal Tax: $%.2f
                    """.formatted(
                    rs.getInt("total_records"),
                    rs.getDouble("total_gross"),
                    rs.getDouble("total_net"),
                    rs.getDouble("total_state"),
                    rs.getDouble("total_federal")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error generating summary: " + e.getMessage());
        }
    }
    /**
     * Loads all payroll records from the database and populates the table model.
     */
    private void loadReports() {
        model.setRowCount(0);

        String sql = "SELECT * FROM payroll";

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
                    rs.getDouble("net_pay"),
                    rs.getDouble("state_tax"),
                    rs.getDouble("federal_tax"),
                    rs.getDouble("social_security"),
                    rs.getDouble("medicare")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error loading reports: " + e.getMessage());
        }
    }
    /**
     * Displays detailed information about the selected payroll record in the report area.
     */
    private void showSelectedPayroll() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        reportArea.setText("""
            PAYROLL REPORT
            ===========================

            Payroll ID: %s
            Employee ID: %s

            Gross Pay: $%s
            Net Pay: $%s

            State Tax: $%s
            Federal Tax: $%s
            Social Security: $%s
            Medicare: $%s
            """.formatted(
            model.getValueAt(row, 0),
            model.getValueAt(row, 1),
            model.getValueAt(row, 2),
            model.getValueAt(row, 3),
            model.getValueAt(row, 4),
            model.getValueAt(row, 5),
            model.getValueAt(row, 6),
            model.getValueAt(row, 7)
        ));
    }
}