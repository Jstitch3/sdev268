package com.abc.payroll.ui;

import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import com.abc.payroll.dao.LoginDAO;

public class LoginFrame extends JFrame {
    private final JPasswordField passwordField;
    private final JTextField usernameField;

    public LoginFrame(){
        setTitle("ABC Payroll - Login");
        setSize(400, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 1));

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        JButton loginButton = new JButton("Login");

        add(new JLabel("Username:"));
        add(usernameField);
        add(new JLabel("Password:"));
        add(passwordField);
        add(loginButton);

        loginButton.addActionListener(e -> login());
    }

    private void login(){
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        String role = LoginDAO.validateLogin(username, password);

        if(role == null){
            JOptionPane.showMessageDialog(this, "Invalid login");
            return;
        }

        JOptionPane.showMessageDialog(this, "Login successful: " + role);

        if(role.equals("ADMIN")){
            new AdminDashboard().setVisible(true);
        } else {
            new EmployeeDashboard(username).setVisible(true);
        }

        this.dispose();
    }
}