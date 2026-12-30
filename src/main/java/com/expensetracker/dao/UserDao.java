
package com.expensetracker.dao;

import com.expensetracker.config.DBConnection;
import com.expensetracker.model.User;

import java.sql.*;

public class UserDao {

    // Check whether email already exists
    public boolean emailExists(String email) {

        String sql = "SELECT user_id FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database error", e);
        }
    }

    // Register a new user
    public boolean registerUser(User user) {

        String sql = "INSERT INTO users (name, email, password) "
                + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());

            int rows = ps.executeUpdate();

            if (rows > 0) {

                try (ResultSet keys = ps.getGeneratedKeys()) {

                    if (keys.next()) {
                        user.setUserId(keys.getInt(1));
                    }
                }

                return true;
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            return false;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Registration failed", e);
        }

        return false;
    }

    // Find user using email
    public User getUserByEmail(String email) {

        String sql = "SELECT user_id, name, email, password "
                + "FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    User user = new User();

                    user.setUserId(rs.getInt("user_id"));
                    user.setName(rs.getString("name"));
                    user.setEmail(rs.getString("email"));
                    user.setPassword(rs.getString("password"));

                    return user;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Login database error", e);
        }

        return null;
    }
}
