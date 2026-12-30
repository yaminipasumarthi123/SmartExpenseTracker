
package com.expensetracker.service;

import com.expensetracker.dao.UserDao;
import com.expensetracker.model.User;

import org.mindrot.jbcrypt.BCrypt;

public class AuthService {

    private final UserDao userDao = new UserDao();

    // Registration
    public String register(
            String name,
            String email,
            String password
    ) {

        name = name.trim();
        email = email.trim().toLowerCase();

        if (name.isEmpty() || email.isEmpty()
                || password == null || password.isEmpty()) {
            return "Please fill all required fields.";
        }

        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return "Please enter a valid email address.";
        }

        if (password.length() < 8) {
            return "Password must contain at least 8 characters.";
        }

        if (userDao.emailExists(email)) {
            return "Email already registered.";
        }

        // Hash password before saving
        String hashedPassword = BCrypt.hashpw(
                password,
                BCrypt.gensalt(12)
        );

        User user = new User(
                name,
                email,
                hashedPassword
        );

        boolean success = userDao.registerUser(user);

        if (success) {
            return "SUCCESS";
        }

        return "Registration failed.";
    }

    // Login
    public User login(String email, String password) {

        if (email == null || password == null
                || email.trim().isEmpty() || password.isEmpty()) {
            return null;
        }

        email = email.trim().toLowerCase();

        User user = userDao.getUserByEmail(email);

        if (user == null) {
            return null;
        }

        // Compare entered password with stored hash
        boolean validPassword = BCrypt.checkpw(
                password,
                user.getPassword()
        );

        if (validPassword) {
            return user;
        }

        return null;
    }
}
