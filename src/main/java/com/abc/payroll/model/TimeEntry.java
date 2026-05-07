package com.abc.payroll.model;

public class TimeEntry {
    private String employeeId;
    private double ptoHours;
    private double[] weeklyHours = new double[7];

    public String getEmployeeId() { return this.employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public double getPtoHours() { return this.ptoHours; }
    public void setPtoHours(double ptoHours) { this.ptoHours = ptoHours; }

    public double[] getWeeklyHours() { return this.weeklyHours; }
    public void setWeeklyHours(double[] weeklyHours) { this.weeklyHours = weeklyHours; }
}