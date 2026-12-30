
package com.expensetracker.ui;

import com.expensetracker.dao.TransactionDao;
import com.expensetracker.model.Transaction;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class AddTransaction extends JDialog {

    private final JComboBox<String> typeBox;
    private final JTextField categoryField;
    private final JTextField amountField;
    private final JTextField descriptionField;
    private final JTextField dateField;

    private final TransactionDao dao = new TransactionDao();
    private final Transaction existingTransaction;
    private final Runnable onSaved;

    public AddTransaction(Window parent, Transaction transaction,
                          Runnable onSaved) {

        super(parent, transaction == null
                        ? "Add Transaction" : "Edit Transaction",
                ModalityType.APPLICATION_MODAL);

        this.existingTransaction = transaction;
        this.onSaved = onSaved;

        typeBox = new JComboBox<>(new String[]{"INCOME", "EXPENSE"});
        categoryField = new JTextField(20);
        amountField = new JTextField(20);
        descriptionField = new JTextField(20);
        dateField = new JTextField(20);

        buildForm();

        if (transaction != null) {
            fillExistingData(transaction);
        }

        setSize(420, 350);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void buildForm() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        panel.add(new JLabel("Transaction Type:"));
        panel.add(typeBox);

        panel.add(new JLabel("Category:"));
        panel.add(categoryField);

        panel.add(new JLabel("Amount:"));
        panel.add(amountField);

        panel.add(new JLabel("Description:"));
        panel.add(descriptionField);

        panel.add(new JLabel("Date (YYYY-MM-DD):"));
        panel.add(dateField);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        panel.add(saveButton);
        panel.add(cancelButton);

        saveButton.addActionListener(e -> saveTransaction());
        cancelButton.addActionListener(e -> dispose());

        add(panel);
    }

    private void fillExistingData(Transaction t) {
        typeBox.setSelectedItem(t.getType());
        categoryField.setText(t.getCategory());
        amountField.setText(t.getAmount().toPlainString());
        descriptionField.setText(t.getDescription());
        dateField.setText(t.getDate().toString());
    }

    private void saveTransaction() {
        try {
            String type = (String) typeBox.getSelectedItem();
            String category = categoryField.getText().trim();
            String amountText = amountField.getText().trim();
            String description = descriptionField.getText().trim();
            String dateText = dateField.getText().trim();

            if (category.isEmpty() || amountText.isEmpty()
                    || dateText.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this, "Please fill all required fields."
                );
                return;
            }

            BigDecimal amount = new BigDecimal(amountText);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(
                        this, "Amount must be greater than zero."
                );
                return;
            }

            LocalDate date = LocalDate.parse(dateText);

            Transaction t = new Transaction(
                    type, category, amount, description, date
            );

            boolean success;

            if (existingTransaction == null) {
                success = dao.addTransaction(t);
            } else {
                t.setId(existingTransaction.getId());
                success = dao.updateTransaction(t);
            }

            if (success) {
                JOptionPane.showMessageDialog(
                        this, "Transaction saved successfully!"
                );

                if (onSaved != null) {
                    onSaved.run();
                }

                dispose();
            } else {
                JOptionPane.showMessageDialog(
                        this, "Could not save transaction. Check the console."
                );
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this, "Enter a valid amount, for example 250.50"
            );
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                    this, "Enter date in YYYY-MM-DD format."
            );
        }
    }
}
