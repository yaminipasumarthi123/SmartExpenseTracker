
package com.expensetracker.ui;

import com.expensetracker.dao.TransactionDao;
import com.expensetracker.model.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TransactionList extends JDialog {

    private final TransactionDao dao = new TransactionDao();

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField;

    private final Runnable onChanged;

    public TransactionList(Window parent, Runnable onChanged) {
        super(parent, "All Transactions", ModalityType.MODELESS);

        this.onChanged = onChanged;

        setSize(850, 450);
        setLocationRelativeTo(parent);

        searchField = new JTextField(20);

        tableModel = new DefaultTableModel(
                new String[]{
                        "S.No", "Type", "Category",
                        "Amount", "Description", "Date",
                        "Database ID"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(
                ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
        );
        // Enable Ctrl + A to select all transactions
        table.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke("control A"), "selectAll");

        table.getActionMap().put("selectAll", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (table.getRowCount() > 0) {
                    table.setRowSelectionInterval(
                            0, table.getRowCount() - 1
                    );
                }
            }
        });

        // Hide the actual database ID column.
        table.getColumnModel().getColumn(6).setMinWidth(0);
        table.getColumnModel().getColumn(6).setMaxWidth(0);
        table.getColumnModel().getColumn(6).setPreferredWidth(0);

        buildUI();
        loadTransactions(dao.getAllTransactions());
    }

    private void buildUI() {

        JPanel topPanel = new JPanel();

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(refreshButton);

        searchButton.addActionListener(e -> searchTransactions());

        searchField.addActionListener(e -> searchTransactions());

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadTransactions(dao.getAllTransactions());
        });

        JScrollPane scrollPane = new JScrollPane(table);

        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(editButton);
        bottomPanel.add(deleteButton);

        editButton.addActionListener(e -> editSelectedTransaction());
        deleteButton.addActionListener(e -> deleteSelectedTransaction());

        setLayout(new BorderLayout(10, 10));

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadTransactions(List<Transaction> transactions) {

        tableModel.setRowCount(0);

        int serialNumber = 1;

        for (Transaction t : transactions) {

            tableModel.addRow(new Object[]{
                    serialNumber++,
                    t.getType(),
                    t.getCategory(),
                    t.getAmount(),
                    t.getDescription(),
                    t.getDate(),
                    t.getId()  // Actual database ID (hidden)
            });
        }
    }

    private void searchTransactions() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadTransactions(dao.getAllTransactions());
        } else {
            loadTransactions(dao.searchTransactions(keyword));
        }
    }

    private void editSelectedTransaction() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a transaction."
            );
            return;
        }

        // Get actual database ID from hidden column.
        int id = (int) tableModel.getValueAt(row, 6);

        Transaction selected = dao.getAllTransactions()
                .stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElse(null);

        if (selected == null) {
            JOptionPane.showMessageDialog(
                    this, "Transaction not found."
            );
            return;
        }

        new AddTransaction(this, selected, () -> {

            loadTransactions(dao.getAllTransactions());

            if (onChanged != null) {
                onChanged.run();
            }

        }).setVisible(true);
    }
    private void deleteSelectedTransaction() {

        // Get all selected rows
        int[] selectedRows = table.getSelectedRows();

        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select at least one transaction."
            );
            return;
        }

        // Ask confirmation
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete "
                        + selectedRows.length
                        + " selected transaction(s)?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            int successCount = 0;
            int failedCount = 0;

            // Delete every selected transaction
            for (int row : selectedRows) {

                // Get actual database ID from hidden column
                int modelRow = table.convertRowIndexToModel(row);

                int id = (int) tableModel.getValueAt(modelRow, 6);

                boolean success = dao.deleteTransaction(id);

                if (success) {
                    successCount++;
                } else {
                    failedCount++;
                }
            }

            // Refresh transaction table
            searchTransactions();

            // Refresh dashboard
            if (successCount > 0 && onChanged != null) {
                onChanged.run();
            }

            JOptionPane.showMessageDialog(
                    this,
                    successCount + " transaction(s) deleted successfully!"
                            + (failedCount > 0
                            ? "\n" + failedCount + " transaction(s) could not be deleted."
                            : "")
            );
        }
    }

}
