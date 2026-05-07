package com.abc.payroll.model;

public class Salary {
    private double baseSalary;
    private int dependents;
    private String employeeId;
    private String medicalType;

    public double getBaseSalary() { return this.baseSalary; }
    public void setBaseSalary(double baseSalary) { this.baseSalary = baseSalary; }

    public int getDependents() { return this.dependents; }
    public void setDependents(int dependents) { this.dependents = dependents; }

    public String getEmployeeId() { return this.employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getMedicalType() { return this.medicalType; }
    public void setMedicalType(String medicalType) { this.medicalType = medicalType; }
}