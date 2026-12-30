
package com.expensetracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Budget {

    private int id;
    private int userId;
    private LocalDate budgetMonth;
    private BigDecimal budgetAmount;

    public Budget() {
    }

    public Budget(int userId, LocalDate budgetMonth,
                  BigDecimal budgetAmount) {
        this.userId = userId;
        this.budgetMonth = budgetMonth;
        this.budgetAmount = budgetAmount;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public LocalDate getBudgetMonth() {
        return budgetMonth;
    }

    public void setBudgetMonth(LocalDate budgetMonth) {
        this.budgetMonth = budgetMonth;
    }

    public BigDecimal getBudgetAmount() {
        return budgetAmount;
    }

    public void setBudgetAmount(BigDecimal budgetAmount) {
        this.budgetAmount = budgetAmount;
    }
}
