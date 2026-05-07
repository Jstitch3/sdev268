package com.abc.payroll.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.abc.payroll.model.User;
import com.abc.payroll.security.SecurityUtil;

public class Database {
    private static final String ADMIN_PASSWORD = "Admin@123";
    private static final String ADMIN_USER = "HR0001";
    private static final String URL = "jdbc:sqlite:payroll.db";

    private Database(){}

    /**
     * Returns a singleton database connection. If the connection is closed or null, it creates a new one.
     */
    public static Connection getConnection() throws SQLException{
        try {
            Class.forName("org.sqlite.JDBC");
        } catch(ClassNotFoundException e){
            System.err.println("SQLite JDBC driver not found: " + e.getMessage());
        }

        Connection conn = DriverManager.getConnection(URL);

        conn.createStatement().execute("PRAGMA busy_timeout = 5000");
        conn.createStatement().execute("PRAGMA foreign_keys = ON;");
        
        return conn;
    }

    /**
     * Creates required tables if they do not already exist.
     * Call once at application startup.
     */
    public static void initialize() {
        String usersTable = """
            CREATE TABLE IF NOT EXISTS users (
                username TEXT PRIMARY KEY,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL
            );
            """;

        String employeesTable = """
            CREATE TABLE IF NOT EXISTS employees (
                employee_id TEXT PRIMARY KEY,
                first_name TEXT NOT NULL,
                last_name TEXT NOT NULL,
                dob TEXT NOT NULL,
                gender TEXT NOT NULL,
                department TEXT NOT NULL,
                job_title TEXT NOT NULL,
                status TEXT NOT NULL,
                pay_type TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE
            );
            """;

        String payrollTable = """
            CREATE TABLE IF NOT EXISTS payroll (
                payroll_id INTEGER PRIMARY KEY AUTOINCREMENT,
                employee_id TEXT NOT NULL,
                gross_pay REAL NOT NULL,
                net_pay REAL NOT NULL,
                state_tax REAL NOT NULL,
                federal_tax REAL NOT NULL,
                social_security REAL NOT NULL,
                medicare REAL NOT NULL,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
            );
            """;
        
        String timeTable = """
            CREATE TABLE IF NOT EXISTS time_entries (
                entry_id INTEGER PRIMARY KEY AUTOINCREMENT,
                employee_id TEXT,
                monday REAL,
                tuesday REAL,
                wednesday REAL,
                thursday REAL,
                friday REAL,
                saturday REAL,
                sunday REAL,
                pto REAL
            );
        """;

        String ptoTable = """
            CREATE TABLE IF NOT EXISTS pto_requests (
                request_id INTEGER PRIMARY KEY AUTOINCREMENT,
                employee_id TEXT,
                start_date TEXT,
                end_date TEXT,
                reason TEXT,
                status TEXT
            );
        """;

        try (
            Connection conn = getConnection();
            Statement stmt = conn.createStatement()
        ) {
            stmt.execute(usersTable);
            stmt.execute(employeesTable);
            stmt.execute(payrollTable);
            stmt.execute(timeTable);
            stmt.execute(ptoTable);

            seedAdmin(conn);
            seedEmployees(conn);

            System.out.println("Database initialized successfully.");

        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }


    /**
     * Seeds the database with a default admin user if it does not already exist.
     */
    private static void seedAdmin(Connection conn) throws SQLException {
        String checkSql = "SELECT username FROM users WHERE username = ?";
        String insertSql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?);";

        try(PreparedStatement check = conn.prepareStatement(checkSql)){
            check.setString(1, ADMIN_USER);

            try(ResultSet rs = check.executeQuery()){
                if(rs.next()) return;
            }
        }

        String hashedPassword = SecurityUtil.hashPassword(ADMIN_PASSWORD);

        User admin = new User(ADMIN_USER, hashedPassword, "ADMIN");

        try(PreparedStatement insert = conn.prepareStatement(insertSql)){
            insert.setString(1, admin.getUsername());
            insert.setString(2, admin.getPasswordHash());
            insert.setString(3, admin.getRole());
            insert.executeUpdate();
        }
    }
    /**
     * Seeds the database with 12 required test employees if they do not already exist.
     */
    private static void seedEmployees(Connection conn) throws SQLException {
        String checkSql = "SELECT employee_id FROM employees WHERE employee_id = ?";
        String insertSql = """
            INSERT INTO employees (
                employee_id, first_name, last_name, dob, gender,
                department, job_title, status, pay_type, email,
                address, city, state
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        // 12 required test employees
        String[][] employees = {
            {"E1001","John","Smith","1995-02-10","Male","IT","Developer","Active","Hourly","john@abc.com", "Street 1", "Indianapolis", "IN"},
            {"E1002","Sarah","Johnson","1990-06-21","Female","HR","Manager","Active","Salary","sarah@abc.com", "Street 2", "Indianapolis", "IN"},
            {"E1003","Michael","Brown","1988-11-05","Male","Finance","Analyst","Active","Hourly","michael@abc.com", "Street 3", "Indianapolis", "IN"},
            {"E1004","Emily","Davis","1992-03-18","Female","IT","Support","Active","Hourly","emily@abc.com", "Street 4", "Indianapolis", "IN"},
            {"E1005","David","Wilson","1985-09-12","Male","Operations","Supervisor","Active","Salary","david@abc.com", "Street 5", "Indianapolis", "IN"},
            {"E1006","Jessica","Taylor","1993-07-30","Female","Sales","Representative","Active","Hourly","jessica@abc.com", "Street 6", "Indianapolis", "IN"},
            {"E1007","Daniel","Anderson","1991-01-25","Male","IT","Developer","Active","Hourly","daniel@abc.com", "Street 7", "Indianapolis", "IN"},
            {"E1008","Laura","Thomas","1989-04-14","Female","HR","Recruiter","Active","Salary","laura@abc.com", "Street 8", "Indianapolis", "IN"},
            {"E1009","James","Moore","1994-12-09","Male","Finance","Clerk","Active","Hourly","james@abc.com", "Street 9", "Indianapolis", "IN"},
            {"E1010","Olivia","Martin","1996-08-22","Female","Marketing","Coordinator","Active","Salary","olivia@abc.com", "Street 10", "Indianapolis", "IN"},
            {"E1011","Ethan","Lee","1990-10-03","Male","IT","Analyst","Active","Hourly","ethan@abc.com", "Street 11", "Indianapolis", "IN"},
            {"E1012","Ava","White","1992-05-17","Female","Operations","Assistant","Active","Hourly","ava@abc.com", "Street 12", "Indianapolis", "IN"}
        };

        for(String[] emp : employees){
            try(PreparedStatement check = conn.prepareStatement(checkSql)){
                check.setString(1, emp[0]);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) continue;
                }
            }

            try(PreparedStatement ps = conn.prepareStatement(insertSql)){
                ps.setString(1, emp[0]); // employee_id
                ps.setString(2, emp[1]); // first_name
                ps.setString(3, emp[2]); // last_name
                ps.setString(4, emp[3]); // dob
                ps.setString(5, emp[4]); // gender
                ps.setString(6, emp[5]); // department
                ps.setString(7, emp[6]); // job_title
                ps.setString(8, emp[7]); // status
                ps.setString(9, emp[8]); // pay_type
                ps.setString(10, emp[9]); // email
                ps.setString(11, emp[10]); // address
                ps.setString(12, emp[11]); // city
                ps.setString(13, emp[12]); // state

                ps.executeUpdate();
            }
        }
    }
}