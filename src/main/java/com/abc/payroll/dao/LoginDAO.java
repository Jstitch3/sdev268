package com.abc.payroll.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.abc.payroll.config.Database;
import com.abc.payroll.security.SecurityUtil;

public class LoginDAO {
    /**
     * Validates user login by checking the username and password against the database.
     */
    public static String validateLogin(String username, String password){
        try {
            try(Connection conn = Database.getConnection()){
                String sql = "SELECT password_hash, role FROM users WHERE username = ?";

                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, username);

                ResultSet rs = ps.executeQuery();

                if(rs.next()){
                    String hash = rs.getString("password_hash");
                    String role = rs.getString("role");

                    if(SecurityUtil.verifyPassword(password, hash)){
                        return role;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        
        return null;
    }
}