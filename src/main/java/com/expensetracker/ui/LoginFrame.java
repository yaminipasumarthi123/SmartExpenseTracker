
package com.expensetracker.ui;

import com.expensetracker.model.User;
import com.expensetracker.service.AuthService;
import com.expensetracker.session.UserSession;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final JTextField emailField;
    private final JPasswordField passwordField;

    private final AuthService authService = new AuthService();

    public LoginFrame() {

        setTitle("Smart Expense Tracker - Login");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));

        panel.setBorder(
                BorderFactory.createEmptyBorder(30, 35, 30, 35)
        );

        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Welcome Back!");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        emailField = new JTextField();
        passwordField = new JPasswordField();

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Create New Account");

        panel.add(title);

        panel.add(new JLabel("Email Address"));
        panel.add(emailField);

        panel.add(new JLabel("Password"));
        panel.add(passwordField);

        panel.add(loginButton);
        panel.add(registerButton);

        add(panel);

        loginButton.addActionListener(e -> login());

        // Press Enter in email field → Move to password field
        emailField.addActionListener(e -> {
            passwordField.requestFocusInWindow();
        });

        // Press Enter in password field → Perform login
        passwordField.addActionListener(e -> {
            login();
        });
        //Register button click
        registerButton.addActionListener(e -> {
            dispose();
            new RegisterFrame().setVisible(true);
        });
    }

    private void login() {

        String email = emailField.getText().trim();

        String password =
                new String(passwordField.getPassword());

        try {

            User user = authService.login(email, password);

            if (user != null) {

                UserSession.setCurrentUser(user);

                JOptionPane.showMessageDialog(
                        this,
                        "Welcome " + user.getName() + "!"
                );

                dispose();

                // Open the existing dashboard
                new Dashboard().setVisible(true);

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid email or password."
                );
            }

        } catch (RuntimeException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to login. Please try again."
            );
        }
    }
}
