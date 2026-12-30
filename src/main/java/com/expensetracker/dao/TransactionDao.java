
package com.expensetracker.dao;

import com.expensetracker.config.DBConnection;
import com.expensetracker.model.Transaction;
import com.expensetracker.session.UserSession;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class TransactionDao {

    // Get currently logged-in user's ID
    private int getUserId() {
        return UserSession.getCurrentUserId();
    }

    // Convert database result into Transaction object
    private Transaction mapTransaction(ResultSet rs)
            throws SQLException {

        Transaction t = new Transaction(
                rs.getString("type"),
                rs.getString("category"),
                rs.getBigDecimal("amount"),
                rs.getString("description"),
                rs.getDate("transaction_date").toLocalDate()
        );

        t.setId(rs.getInt("id"));

        return t;
    }

    // 1. Add transaction for logged-in user
    public boolean addTransaction(Transaction t) {

        String sql = "INSERT INTO transactions "
                + "(user_id, type, category, amount, "
                + "description, transaction_date) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, getUserId());
            ps.setString(2, t.getType());
            ps.setString(3, t.getCategory());
            ps.setBigDecimal(4, t.getAmount());
            ps.setString(5, t.getDescription());
            ps.setDate(6, Date.valueOf(t.getDate()));

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. Get only current user's transactions
    public List<Transaction> getAllTransactions() {

        List<Transaction> list = new ArrayList<>();

        String sql = "SELECT * FROM transactions "
                + "WHERE user_id = ? "
                + "ORDER BY transaction_date DESC, id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, getUserId());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(mapTransaction(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // 3. Update only current user's transaction
    public boolean updateTransaction(Transaction t) {

        String sql = "UPDATE transactions SET "
                + "type=?, category=?, amount=?, "
                + "description=?, transaction_date=? "
                + "WHERE id=? AND user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, t.getType());
            ps.setString(2, t.getCategory());
            ps.setBigDecimal(3, t.getAmount());
            ps.setString(4, t.getDescription());
            ps.setDate(5, Date.valueOf(t.getDate()));
            ps.setInt(6, t.getId());
            ps.setInt(7, getUserId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 4. Delete only current user's transaction
    public boolean deleteTransaction(int id) {

        String sql = "DELETE FROM transactions "
                + "WHERE id=? AND user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setInt(2, getUserId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 5. Calculate current user's income or expenses
    public BigDecimal getTotalByType(String type) {

        String sql = "SELECT COALESCE(SUM(amount), 0) AS total "
                + "FROM transactions "
                + "WHERE type=? AND user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, type);
            ps.setInt(2, getUserId());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return BigDecimal.ZERO;
    }

    // 6. Search only current user's transactions
    public List<Transaction> searchTransactions(String keyword) {

        List<Transaction> list = new ArrayList<>();

        String sql = "SELECT * FROM transactions "
                + "WHERE user_id=? AND "
                + "(type LIKE ? OR category LIKE ? "
                + "OR description LIKE ? "
                + "OR CAST(transaction_date AS CHAR) LIKE ?) "
                + "ORDER BY transaction_date DESC, id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setInt(1, getUserId());
            ps.setString(2, search);
            ps.setString(3, search);
            ps.setString(4, search);
            ps.setString(5, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(mapTransaction(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // 7. Get current user's category-wise expenses
    public Map<String, BigDecimal> getExpenseByCategory() {

        Map<String, BigDecimal> categoryTotals =
                new LinkedHashMap<>();

        String sql = "SELECT category, SUM(amount) AS total "
                + "FROM transactions "
                + "WHERE type='EXPENSE' AND user_id=? "
                + "GROUP BY category "
                + "ORDER BY total DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, getUserId());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    categoryTotals.put(
                            rs.getString("category"),
                            rs.getBigDecimal("total")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return categoryTotals;
    }
}
