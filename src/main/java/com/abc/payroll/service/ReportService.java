package com.abc.payroll.service;

import java.io.FileWriter;
import java.io.IOException;

public class ReportService {
    public static void writeReport(String report){
        try {
            try (FileWriter fw = new FileWriter("payroll_report.txt")) {
                fw.write(report);
            }
        } catch (IOException e) {
            System.err.println("Error writing report: " + e.getMessage());
        }
    }
}