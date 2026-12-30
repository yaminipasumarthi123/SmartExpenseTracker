
package com.expensetracker.ui;

import com.expensetracker.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {

    private final JTextField nameField;
    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final JPasswordField confirmPasswordField;

    private final AuthService authService = new AuthService();

    public RegisterFrame() {

        setTitle("Smart Expense Tracker - Register");
        setSize(420, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Create Your Account");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        nameField = new JTextField();
        emailField = new JTextField();
        passwordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();

        JButton registerButton = new JButton("Register");
        JButton loginButton = new JButton("Already have an account? Login");

        panel.add(title);
        panel.add(new JLabel("Full Name"));
        panel.add(nameField);
        panel.add(new JLabel("Email Address"));
        panel.add(emailField);
        panel.add(new JLabel("Password (minimum 8 characters)"));
        panel.add(passwordField);
        panel.add(new JLabel("Confirm Password"));
        panel.add(confirmPasswordField);
        panel.add(registerButton);
        panel.add(loginButton);

        add(panel);

        registerButton.addActionListener(e -> register());

        loginButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }

    private void register() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();

        String password =
                new String(passwordField.getPassword());

        String confirmPassword =
                new String(confirmPasswordField.getPassword());

        if (!password.equals(confirmPassword)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Passwords do not match."
            );

            return;
        }

        try {

            String result = authService.register(
                    name,
                    email,
                    password
            );

            if (result.equals("SUCCESS")) {

                JOptionPane.showMessageDialog(
                        this,
                        "Registration successful! Please login."
                );

                dispose();
                new LoginFrame().setVisible(true);

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        result
                );
            }

        } catch (RuntimeException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to register. Please try again."
            );
        }
    }
}
