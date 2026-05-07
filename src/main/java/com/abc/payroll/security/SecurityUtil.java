package com.abc.payroll.security;

import org.mindrot.jbcrypt.BCrypt;

public class SecurityUtil {
    // Hash a password using BCrypt
    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    // Verify a password against a hashed password
    public static boolean verifyPassword(String password, String storedHash) {
        return BCrypt.checkpw(password, storedHash);
    }
}