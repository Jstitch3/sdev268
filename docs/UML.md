# UML / Actors Documentation

## Actors

## Admin

Responsibilities:

- Login
- Add employee
- Edit employee
- Delete employee
- Search employees
- Manage salary
- Calculate payroll
- Generate reports
- Approve PTO requests

---

## Employee

Responsibilities:

- Login
- Enter hours worked
- Submit PTO request
- Calculate paycheck
- View payroll details

---

## Use Case Diagram

```text
+--------------------+
|       Admin        |
+--------------------+
| Login              |
| Add Employee       |
| Edit Employee      |
| Delete Employee    |
| Search Employee    |
| Manage Salary      |
| Calculate Payroll  |
| Reports            |
| Approve PTO        |
+--------------------+

+--------------------+
|      Employee      |
+--------------------+
| Login              |
| Enter Hours        |
| PTO Request        |
| Calculate Paycheck |
+--------------------+
```

---

## Class Diagram

```text
Main
 ├── LoginFrame
 ├── AdminDashboard
 ├── EmployeeDashboard
 ├── Database
 ├── SecurityUtil
 ├── EmployeeFrame
 ├── SalaryFrame
 ├── PayrollFrame
 ├── ReportsFrame
 ├── EnterHoursFrame
 ├── PTORequestFrame
 └── CalculatePaycheckFrame
```
