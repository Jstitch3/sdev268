package com.abc.payroll.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.abc.payroll.config.Database;
import com.abc.payroll.model.Employee;

public class EmployeeDAO {
    public static List<Employee> getAllEmployees(){
        List<Employee> list = new ArrayList<>();

        try {
            try(Connection conn = Database.getConnection()){
                PreparedStatement ps = conn.prepareStatement("SELECT * FROM employees");
                ResultSet rs = ps.executeQuery();

                while(rs.next()){
                    Employee emp = new Employee();
                    emp.setDepartment(rs.getString("department"));
                    emp.setEmail(rs.getString("email"));
                    emp.setEmployeeId(rs.getString("employee_id"));
                    emp.setFirstName(rs.getString("first_name"));
                    emp.setLastName(rs.getString("last_name"));

                    list.add(emp);
                }
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }

        return list;
    }
}