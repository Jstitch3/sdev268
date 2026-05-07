package com.abc.payroll.service;

public class PayrollService {
    // TAX RATES (Employee + Employer)
    private static final double FEDERAL_TAX = 0.0765;
    private static final double SOCIAL_SECURITY_TAX = 0.062;
    private static final double STATE_TAX = 0.0315;
    private static final double MEDICARE_TAX = 0.0145;

    // MEDICAL COSTS
    private static final double MEDICAL_SINGLE = 50.0;
    private static final double MEDICAL_FAMILY = 100.0;

    // DEPENDENT STIPEND
    private static final double DEPENDENT_STIPEND = 45.0;

    // =========================
    // GROSS PAY CALCULATION
    // =========================
    /**
     * Calculates gross pay based on hours worked and hourly rate.
     */
    public static double calculateGross(double hours, double rate) {
        return hours * rate;
    }

    // =========================
    // PRETAX DEDUCTIONS
    // =========================
    /**
     * Calculates dependent stipend based on the number of dependents. Each dependent adds a fixed stipend amount.
     */
    public static double calculateDependentStipend(int dependents) {
        return dependents * DEPENDENT_STIPEND;
    }
    /**
     * Calculates medical deduction based on the type of coverage (single or family).
     */
    public static double calculateMedicalDeduction(String type) {
        if (type == null) return 0;
        return "family".equals(type) ? MEDICAL_FAMILY : MEDICAL_SINGLE;
    }
    /**
     * Calculates the total pretax deductions by combining the dependent stipend and medical deduction.
     */
    public static double calculatePretaxTotal(String medicalType, int dependents) {
        return calculateDependentStipend(dependents) - calculateMedicalDeduction(medicalType);
    }

    // =========================
    // TAXABLE INCOME
    // =========================
    /**
     * Calculates taxable income by subtracting pretax adjustments from gross pay. This is the amount on which taxes will be calculated.
     */
    public static double calculateTaxableIncome(double gross, double pretaxAdjustments) {
        return gross - pretaxAdjustments;
    }

    // =========================
    // TAXES (EMPLOYEE)
    // =========================
    /**
     * Calculates federal tax based on the taxable income and the predefined federal tax rate.
     */
    public static double calculateFederalTax(double taxable) {
        return taxable * FEDERAL_TAX;
    }
    /**
     * Calculates Medicare tax based on the taxable income and the predefined Medicare tax rate.
     */
    public static double calculateMedicare(double taxable) {
        return taxable * MEDICARE_TAX;
    }
    /**
     * Calculates Social Security tax based on the taxable income and the predefined Social Security tax rate.
     */
    public static double calculateSocialSecurity(double taxable) {
        return taxable * SOCIAL_SECURITY_TAX;
    }
    /**
     * Calculates state tax based on the taxable income and the predefined state tax rate.
     */
    public static double calculateStateTax(double taxable) {
        return taxable * STATE_TAX;
    }

    public static double calculateTotalTaxes(double taxable) {
        return calculateStateTax(taxable) + calculateFederalTax(taxable) + calculateSocialSecurity(taxable) + calculateMedicare(taxable);
    }

    // =========================
    // NET PAY
    // =========================
    /**
     * Calculates net pay by subtracting total taxes from taxable income. This is the final amount the employee takes home after all deductions and taxes.
     */
    public static double calculateNet(double taxableIncome) {
        return taxableIncome - calculateTotalTaxes(taxableIncome);
    }

    // =========================
    // EMPLOYER COST (optional requirement support)
    // =========================
    /**
     * Calculates the total employer tax contribution based on the taxable income. This includes the employer's share of federal tax, state tax, Social Security, and Medicare.
     */
    public static double calculateEmployerTax(double taxableIncome) {
        return taxableIncome * (STATE_TAX + FEDERAL_TAX + SOCIAL_SECURITY_TAX + MEDICARE_TAX);
    }
}