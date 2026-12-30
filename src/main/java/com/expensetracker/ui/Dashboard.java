

package com.expensetracker.ui;

import com.expensetracker.dao.TransactionDao;
import com.expensetracker.model.Transaction;
import com.expensetracker.session.UserSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class Dashboard extends JFrame {

    private final TransactionDao transactionDao =
            new TransactionDao();

    private JLabel incomeLabel;
    private JLabel expenseLabel;
    private JLabel balanceLabel;

    private DefaultTableModel tableModel;
    private ExpenseChartPanel chartPanel;

    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(
                    new Locale("en", "IN")
            );

    public Dashboard() {

        setTitle("Smart Expense Tracker - Dashboard");

        setSize(1100, 700);

        setMinimumSize(new Dimension(800, 500));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        createSidebar();

        createMainContent();

        refreshDashboard();
    }

    // ================= SIDEBAR =================

    private void createSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setLayout(
                new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        sidebar.setBackground(new Color(35, 45, 60));

        sidebar.setPreferredSize(new Dimension(230, 0));

        sidebar.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 15, 20, 15
                )
        );

        JLabel title = new JLabel("Expense Tracker");

        title.setForeground(Color.WHITE);

        title.setFont(new Font("Arial", Font.BOLD, 20));

        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(title);

        sidebar.add(Box.createVerticalStrut(10));

        JLabel subtitle =
                new JLabel("Personal Finance Manager");

        subtitle.setForeground(Color.LIGHT_GRAY);

        subtitle.setFont(new Font("Arial", Font.PLAIN, 11));

        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(subtitle);

        sidebar.add(Box.createVerticalStrut(30));

        // Logged-in user's email

        String email = UserSession.getCurrentUser().getEmail();

        JLabel emailLabel = new JLabel(
                "<html><div style='width:180px;'>"
                        + email +
                        "</div></html>"
        );

        emailLabel.setForeground(Color.WHITE);

        emailLabel.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(emailLabel);

        sidebar.add(Box.createVerticalStrut(30));

        // Dashboard button

        JButton dashboardButton =
                createSidebarButton("Dashboard");

        dashboardButton.addActionListener(
                e -> refreshDashboard()
        );

        sidebar.add(dashboardButton);

        sidebar.add(Box.createVerticalStrut(10));

        // Transactions button

        JButton transactionsButton =
                createSidebarButton("Transactions");

        transactionsButton.addActionListener(
                e -> openTransactionList()
        );

        sidebar.add(transactionsButton);

        sidebar.add(Box.createVerticalStrut(10));

        // Add Transaction button

        JButton addTransactionButton =
                createSidebarButton("Add Transaction");

        addTransactionButton.addActionListener(
                e -> openAddTransaction()
        );

        sidebar.add(addTransactionButton);

        sidebar.add(Box.createVerticalStrut(10));

        // Monthly Budget button

        JButton budgetButton =
                createSidebarButton("Monthly Budget");

        budgetButton.addActionListener(
                e -> openBudgetWindow()
        );

        sidebar.add(budgetButton);

        // Push Logout button to bottom

        sidebar.add(Box.createVerticalGlue());

        // Logout button

        JButton logoutButton =
                createSidebarButton("Logout");

        logoutButton.setBackground(
                new Color(180, 55, 55)
        );

        logoutButton.addActionListener(
                e -> logout()
        );

        sidebar.add(logoutButton);

        add(sidebar, BorderLayout.WEST);
    }

    // ================= SIDEBAR BUTTON =================

    private JButton createSidebarButton(String text) {

        JButton button = new JButton(text);

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setBackground(new Color(55, 70, 90));

        button.setForeground(Color.WHITE);

        button.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // ================= OPEN TRANSACTION LIST =================

    private void openTransactionList() {

        TransactionList transactionList =
                new TransactionList(
                        this,
                        this::refreshDashboard
                );

        transactionList.setVisible(true);
    }

    // ================= OPEN ADD TRANSACTION =================

    private void openAddTransaction() {

        AddTransaction addTransaction =
                new AddTransaction(
                        this,
                        null,
                        this::refreshDashboard
                );

        addTransaction.setVisible(true);
    }

    // ================= BUDGET WINDOW =================

    private void openBudgetWindow() {

        JFrame budgetFrame =
                new JFrame("Monthly Budget Tracking");

        budgetFrame.setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        budgetFrame.setSize(750, 550);

        budgetFrame.setLocationRelativeTo(this);

        BudgetPanel budgetPanel = new BudgetPanel();

        budgetFrame.add(budgetPanel);

        budgetFrame.setVisible(true);
    }

    // ================= LOGOUT =================

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            UserSession.logout();

            dispose();

            new LoginFrame().setVisible(true);
        }
    }

    // ================= MAIN CONTENT =================

    private void createMainContent() {

        JPanel mainPanel =
                new JPanel(new BorderLayout(15, 15));

        mainPanel.setBackground(
                new Color(245, 247, 250)
        );

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        25, 25, 25, 25
                )
        );

        // Header

        JPanel headerPanel =
                new JPanel(new BorderLayout());

        headerPanel.setOpaque(false);

        JLabel heading = new JLabel("Dashboard");

        heading.setFont(
                new Font("Arial", Font.BOLD, 28)
        );

        JButton refreshButton =
                new JButton("Refresh");

        refreshButton.addActionListener(
                e -> refreshDashboard()
        );

        headerPanel.add(heading, BorderLayout.WEST);

        headerPanel.add(refreshButton, BorderLayout.EAST);

        mainPanel.add(
                headerPanel,
                BorderLayout.NORTH
        );

        // Center content

        JPanel centerPanel = new JPanel();

        centerPanel.setLayout(
                new BoxLayout(
                        centerPanel,
                        BoxLayout.Y_AXIS
                )
        );

        centerPanel.setOpaque(false);

        // Summary cards

        JPanel cardsPanel =
                new JPanel(
                        new GridLayout(1, 3, 15, 15)
                );

        cardsPanel.setOpaque(false);

        incomeLabel = new JLabel("₹0.00");

        expenseLabel = new JLabel("₹0.00");

        balanceLabel = new JLabel("₹0.00");

        cardsPanel.add(
                createSummaryCard(
                        "Total Income",
                        incomeLabel,
                        new Color(46, 125, 50)
                )
        );

        cardsPanel.add(
                createSummaryCard(
                        "Total Expenses",
                        expenseLabel,
                        new Color(198, 40, 40)
                )
        );

        cardsPanel.add(
                createSummaryCard(
                        "Balance",
                        balanceLabel,
                        new Color(21, 101, 192)
                )
        );

        centerPanel.add(cardsPanel);

        centerPanel.add(
                Box.createVerticalStrut(25)
        );

        // Recent Transactions heading

        JPanel recentHeader =
                new JPanel(new BorderLayout());

        recentHeader.setOpaque(false);

        JLabel recentTitle =
                new JLabel("Recent Transactions");

        recentTitle.setFont(
                new Font("Arial", Font.BOLD, 20)
        );

        JButton viewAllButton =
                new JButton("View All");

        viewAllButton.addActionListener(
                e -> openTransactionList()
        );

        recentHeader.add(
                recentTitle,
                BorderLayout.WEST
        );

        recentHeader.add(
                viewAllButton,
                BorderLayout.EAST
        );

        centerPanel.add(recentHeader);

        centerPanel.add(
                Box.createVerticalStrut(10)
        );

        // Recent Transactions table

        String[] columns = {
                "S.No",
                "Type",
                "Category",
                "Amount",
                "Description",
                "Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column
            ) {
                return false;
            }
        };

        JTable recentTable =
                new JTable(tableModel);

        recentTable.setRowHeight(30);

        recentTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        recentTable.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        JScrollPane tableScrollPane =
                new JScrollPane(recentTable);

        tableScrollPane.setPreferredSize(
                new Dimension(700, 220)
        );

        centerPanel.add(tableScrollPane);

        centerPanel.add(
                Box.createVerticalStrut(25)
        );

        // Expense chart heading

        JLabel chartTitle =
                new JLabel("Expense Analysis");

        chartTitle.setFont(
                new Font("Arial", Font.BOLD, 20)
        );

        centerPanel.add(chartTitle);

        centerPanel.add(
                Box.createVerticalStrut(10)
        );

        // Expense chart

        chartPanel = new ExpenseChartPanel();

        chartPanel.setPreferredSize(
                new Dimension(700, 250)
        );

        centerPanel.add(chartPanel);

        // ================= DASHBOARD SCROLLING =================

        JScrollPane dashboardScrollPane =
                new JScrollPane(centerPanel);

        dashboardScrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        dashboardScrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        dashboardScrollPane.setBorder(null);

        dashboardScrollPane
                .getVerticalScrollBar()
                .setUnitIncrement(20);

        dashboardScrollPane
                .getHorizontalScrollBar()
                .setUnitIncrement(20);

        dashboardScrollPane
                .getViewport()
                .setBackground(new Color(245, 247, 250));

        mainPanel.add(
                dashboardScrollPane,
                BorderLayout.CENTER
        );

        add(mainPanel, BorderLayout.CENTER);
    }

    // ================= SUMMARY CARD =================

    private JPanel createSummaryCard(
            String title,
            JLabel amountLabel,
            Color color
    ) {

        JPanel card = new JPanel();

        card.setLayout(
                new BoxLayout(
                        card,
                        BoxLayout.Y_AXIS
                )
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 220, 220)
                        ),
                        BorderFactory.createEmptyBorder(
                                20, 15, 20, 15
                        )
                )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        amountLabel.setFont(
                new Font("Arial", Font.BOLD, 22)
        );

        amountLabel.setForeground(color);

        card.add(titleLabel);

        card.add(
                Box.createVerticalStrut(15)
        );

        card.add(amountLabel);

        return card;
    }

    // ================= REFRESH DASHBOARD =================

    private void refreshDashboard() {

        BigDecimal income =
                transactionDao.getTotalByType("INCOME");

        BigDecimal expense =
                transactionDao.getTotalByType("EXPENSE");

        BigDecimal balance =
                income.subtract(expense);

        incomeLabel.setText(
                currency.format(income)
        );

        expenseLabel.setText(
                currency.format(expense)
        );

        balanceLabel.setText(
                currency.format(balance)
        );

        loadRecentTransactions();

        if (chartPanel != null) {

            chartPanel.refreshChart();
        }
    }

    // ================= LOAD RECENT TRANSACTIONS =================

    private void loadRecentTransactions() {

        tableModel.setRowCount(0);

        List<Transaction> transactions =
                transactionDao.getAllTransactions();

        int serialNumber = 1;

        for (Transaction t : transactions) {

            if (serialNumber > 5) {
                break;
            }

            tableModel.addRow(
                    new Object[]{

                            serialNumber++,

                            t.getType(),

                            t.getCategory(),

                            currency.format(t.getAmount()),

                            t.getDescription(),

                            t.getDate()
                    }
            );
        }
    }
}
