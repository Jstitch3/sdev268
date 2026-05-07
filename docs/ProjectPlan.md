# ABC Company Payroll System – Project Development Plan

## Project Overview

The ABC Company Payroll System is a Java desktop application designed to manage employee payroll processing, employee records, salary management, PTO requests, and reporting.

The goal of this project is to create a secure payroll system that supports:

- Admin login
- Employee login
- Employee management
- Salary management
- Time entry
- PTO requests
- Payroll calculations
- Reporting

---

## Technologies Used

| Component | Technology |
|---|---|
| Programming Language | Java |
| GUI | Java Swing |
| Database | SQLite |
| Security | BCrypt Password Hashing |
| IDE | Visual Studio Code |
| Version Control | Git + GitHub |

---

## Application Screens

## Login Screens

1. Login Screen
2. User Type Selection
3. Exit Program

Total: **3**

---

## Admin Dashboard Screens

1. Employee Management
2. Salary Management
3. Calculate Payroll
4. Search Employees
5. Reports
6. Application Information
7. Logout

Total: **7**

---

## Employee Dashboard Screens

1. Enter Hours
2. PTO Request
3. Calculate Paycheck
4. Logout

Total: **4**

---

## Total Screens

Overall application contains:

3 + 7 + 4 = **14 total screens**

---

## Database Design

Database Type:

### SQLite Relational Database

Database File:

```text
payroll.db
```

Tables:

- users
- employees
- salaries
- payroll
- time_entries
- pto_requests

---

## Algorithms Used

## Payroll Calculation Algorithm

Used for:

- gross pay
- overtime
- deductions
- taxes
- net pay

Formula:

Gross Pay:

Regular Hours × Pay Rate

-

Overtime Hours × 1.5 × Pay Rate

Pretax deductions:

- Medical
- Dependents

Taxes:

- Indiana Tax = 3.15%
- Federal = 7.65%
- Social Security = 6.2%
- Medicare = 1.45%

Net Pay:

Gross − Deductions − Taxes

Reason:

This algorithm directly matches payroll requirements.

---

## Validation Algorithm

Used for:

- email validation
- DOB validation
- minimum age 18
- valid departments
- valid titles
- max 24 hours/day
- numeric salary validation

Reason:

Protects data quality.

---

## Search Algorithm

Uses SQL LIKE operator:

```sql
SELECT * FROM employees
WHERE first_name LIKE '%keyword%'
```

Reason:

Allows fast partial matching.

---

## Authentication Algorithm

Uses BCrypt:

```java
SecurityUtil.hashPassword(password);
SecurityUtil.verifyPassword(password, hash);
```

Reason:

Passwords are encrypted and secure.
