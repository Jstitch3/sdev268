package com.abc.payroll.model;

public class PayrollRecord {
    private String employeeId;
    private double federalTax;
    private double grossPay;
    private double medicare;
    private double netPay;
    private double socialSecurity;
    private double stateTax;

    public String getEmployeeId() { return this.employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public double getFederalTax() { return this.federalTax; }
    public void setFederalTax(double federalTax) { this.federalTax = federalTax; }

    public double getGrossPay() { return this.grossPay; }
    public void setGrossPay(double grossPay) { this.grossPay = grossPay; }

    public double getMedicare() { return this.medicare; }
    public void setMedicare(double medicare) { this.medicare = medicare; }

    public double getNetPay() { return this.netPay; }
    public void setNetPay(double netPay) { this.netPay = netPay; }

    public double getSocialSecurity() { return this.socialSecurity; }
    public void setSocialSecurity(double socialSecurity) { this.socialSecurity = socialSecurity; }

    public double getStateTax() { return this.stateTax; }
    public void setStateTax(double stateTax) { this.stateTax = stateTax; }
}