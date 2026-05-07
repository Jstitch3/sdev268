package com.abc.payroll;

import javax.swing.SwingUtilities;

import com.abc.payroll.config.Database;
import com.abc.payroll.ui.LoginFrame;

public class Main {
    public static void main(String[] args){
        Database.initialize();
        
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}