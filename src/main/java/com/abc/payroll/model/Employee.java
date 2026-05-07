package com.abc.payroll.model;

import java.util.Date;

public class Employee {
    private String department;
    private Date dob;
    private String email;
    private String employeeId;
    private String firstName;
    private String gender;
    private String jobTitle;
    private String lastName;
    private String payType;
    private String status;

    public Employee() {}

    public String getDepartment() { return this.department; }
    public void setDepartment(String department) { this.department = department; }

    public Date getDob() { return this.dob; }
    public void setDob(Date dob) { this.dob = dob; }

    public String getEmail() { return this.email; }
    public void setEmail(String email) { this.email = email; }

    public String getEmployeeId() { return this.employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getFirstName() { return this.firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getGender() { return this.gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getJobTitle() { return this.jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getLastName() { return this.lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getPayType() { return this.payType; }
    public void setPayType(String payType) { this.payType = payType; }

    public String getStatus() { return this.status; }
    public void setStatus(String status) { this.status = status; }
}