
package com.expensetracker.ui;

import com.expensetracker.dao.BudgetDao;
import com.expensetracker.model.Budget;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class BudgetPanel extends JPanel {

    private final BudgetDao budgetDao = new BudgetDao();

    private JTextField budgetField;
    private JLabel budgetLabel;
    private JLabel expenseLabel;
    private JLabel remainingLabel;
    private JLabel statusLabel;
    private JProgressBar progressBar;

    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    public BudgetPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        createUI();
        loadBudgetDetails();
    }

    private void createUI() {

        JLabel heading = new JLabel("Monthly Budget Tracking");
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel monthLabel = new JLabel(
                LocalDate.now().format(
                        DateTimeFormatter.ofPattern("MMMM yyyy")
                )
        );
        monthLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(heading, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        JLabel setBudgetTitle = new JLabel("Set Your Monthly Budget");
        setBudgetTitle.setFont(new Font("Arial", Font.BOLD, 18));

        budgetField = new JTextField();
        budgetField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        budgetField.setFont(new Font("Arial", Font.PLAIN, 16));

        JButton saveButton = new JButton("Save Budget");
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        saveButton.setBackground(new Color(46, 125, 50));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);

        saveButton.addActionListener(e -> saveBudget());

        content.add(setBudgetTitle);
        content.add(Box.createVerticalStrut(12));
        content.add(budgetField);
        content.add(Box.createVerticalStrut(12));
        content.add(saveButton);
        content.add(Box.createVerticalStrut(30));

        JSeparator separator = new JSeparator();
        content.add(separator);
        content.add(Box.createVerticalStrut(25));

        JLabel summaryTitle = new JLabel("Budget Summary");
        summaryTitle.setFont(new Font("Arial", Font.BOLD, 20));

        budgetLabel = createSummaryLabel();
        expenseLabel = createSummaryLabel();
        remainingLabel = createSummaryLabel();

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(400, 25));

        statusLabel = new JLabel("Set your monthly budget to get started.");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));

        content.add(summaryTitle);
        content.add(Box.createVerticalStrut(20));
        content.add(budgetLabel);
        content.add(Box.createVerticalStrut(12));
        content.add(expenseLabel);
        content.add(Box.createVerticalStrut(12));
        content.add(remainingLabel);
        content.add(Box.createVerticalStrut(20));
        content.add(progressBar);
        content.add(Box.createVerticalStrut(15));
        content.add(statusLabel);

        add(content, BorderLayout.CENTER);
    }

    private JLabel createSummaryLabel() {
        JLabel label = new JLabel();
        label.setFont(new Font("Arial", Font.PLAIN, 16));
        return label;
    }

    private void saveBudget() {

        String input = budgetField.getText().trim();

        if (input.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your monthly budget."
            );
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(input);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Budget must be greater than zero."
                );
                return;
            }

            boolean saved = budgetDao.saveOrUpdateBudget(amount);

            if (saved) {
                JOptionPane.showMessageDialog(
                        this,
                        "Monthly budget saved successfully!"
                );
                loadBudgetDetails();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to save budget. Please try again."
                );
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid amount."
            );
        }
    }

    public void loadBudgetDetails() {

        Budget budget = budgetDao.getCurrentMonthBudget();
        BigDecimal expenses = budgetDao.getCurrentMonthExpenses();

        if (budget == null) {

            budgetLabel.setText("Monthly Budget: Not set");
            expenseLabel.setText(
                    "Total Expenses: " + currency.format(expenses)
            );
            remainingLabel.setText("Remaining Budget: --");

            progressBar.setValue(0);
            progressBar.setString("No budget set");

            statusLabel.setText(
                    "Please set your budget for this month."
            );

            return;
        }

        BigDecimal budgetAmount = budget.getBudgetAmount();
        BigDecimal remaining = budgetAmount.subtract(expenses);

        budgetField.setText(budgetAmount.toPlainString());

        budgetLabel.setText(
                "Monthly Budget: " + currency.format(budgetAmount)
        );

        expenseLabel.setText(
                "Total Expenses: " + currency.format(expenses)
        );

        remainingLabel.setText(
                "Remaining Budget: " + currency.format(remaining)
        );

        int percentage = expenses
                .multiply(BigDecimal.valueOf(100))
                .divide(budgetAmount, 0, java.math.RoundingMode.HALF_UP)
                .min(BigDecimal.valueOf(Integer.MAX_VALUE))
                .intValue();

        progressBar.setValue(Math.min(percentage, 100));

        if (expenses.compareTo(budgetAmount) > 0) {

            progressBar.setString("Budget exceeded");

            statusLabel.setForeground(Color.RED);
            statusLabel.setText(
                    "Warning! You exceeded your budget by "
                            + currency.format(remaining.abs())
            );

        } else if (expenses.compareTo(budgetAmount) == 0) {

            progressBar.setString("100% used");

            statusLabel.setForeground(new Color(220, 120, 0));
            statusLabel.setText(
                    "Your monthly budget is fully used!"
            );

        } else {

            progressBar.setString(percentage + "% used");

            statusLabel.setForeground(new Color(46, 125, 50));
            statusLabel.setText(
                    "You are within your monthly budget."
            );
        }
    }
}
