
package com.expensetracker.dao;

import com.expensetracker.config.DBConnection;
import com.expensetracker.model.Budget;
import com.expensetracker.session.UserSession;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;

public class BudgetDao {

    public boolean saveOrUpdateBudget(BigDecimal amount) {

        int userId = UserSession.getCurrentUserId();
        LocalDate month = LocalDate.now()
                .withDayOfMonth(1);

        String sql = """
            INSERT INTO monthly_budgets
            (user_id, budget_month, budget_amount)
            VALUES (?, ?, ?)
            ON DUPLICATE KEY UPDATE
            budget_amount = VALUES(budget_amount)
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(month));
            ps.setBigDecimal(3, amount);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Budget getCurrentMonthBudget() {

        int userId = UserSession.getCurrentUserId();

        LocalDate month = LocalDate.now()
                .withDayOfMonth(1);

        String sql = """
            SELECT * FROM monthly_budgets
            WHERE user_id = ? AND budget_month = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(month));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Budget budget = new Budget();

                    budget.setId(rs.getInt("id"));
                    budget.setUserId(rs.getInt("user_id"));
                    budget.setBudgetMonth(
                            rs.getDate("budget_month").toLocalDate());
                    budget.setBudgetAmount(
                            rs.getBigDecimal("budget_amount"));

                    return budget;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public BigDecimal getCurrentMonthExpenses() {

        int userId = UserSession.getCurrentUserId();

        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.withDayOfMonth(1);
        LocalDate nextMonth = firstDay.plusMonths(1);

        String sql = """
            SELECT COALESCE(SUM(amount), 0)
            FROM transactions
            WHERE user_id = ?
            AND type = 'Expense'
            AND transaction_date >= ?
            AND transaction_date < ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(firstDay));
            ps.setDate(3, Date.valueOf(nextMonth));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return BigDecimal.ZERO;
    }
}
