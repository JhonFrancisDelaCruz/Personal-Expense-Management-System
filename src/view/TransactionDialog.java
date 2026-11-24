package view;

import model.Category;
import model.Transaction;
import service.CategoryService;
import service.TransactionService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Modal Popup Dialog for Adding and Editing Transactions.
 * Formatted with clean NetBeans Swing styling and validation popups.
 */
public class TransactionDialog extends javax.swing.JDialog {

    private final CategoryService categoryService = new CategoryService();
    private final TransactionService transactionService = new TransactionService();

    private final boolean isEdit;
    private final Transaction transactionToEdit;
    private boolean saved = false;

    // Form Components
    private JComboBox<String> typeComboBox;
    private JComboBox<Category> categoryComboBox;
    private JTextField descriptionField;
    private JTextField amountField;
    private JTextField dateField;
    private JButton saveButton;
    private JButton cancelButton;
    private JButton todayButton;

    public TransactionDialog(Frame parent, boolean isEdit, Transaction transaction, String defaultType) {
        super(parent, isEdit ? "Edit Transaction" : "Add New Transaction", true);
        this.isEdit = isEdit;
        this.transactionToEdit = transaction;

        initComponents(defaultType);
        if (isEdit && transaction != null) {
            populateFields(transaction);
        }

        setSize(460, 480);
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    private void initComponents(String defaultType) {
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(51, 51, 51));
        headerPanel.setPreferredSize(new Dimension(460, 55));
        headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 15));

        JLabel titleLabel = new JLabel(isEdit ? "Edit Transaction" : "Add New Transaction");
        titleLabel.setFont(new Font("Segoe UI Black", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        getContentPane().add(headerPanel, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 15, 25));
        formPanel.setLayout(new GridLayout(5, 1, 10, 14));

        // 1. Transaction Type (Income / Expense)
        JPanel typePanel = new JPanel(new BorderLayout(8, 4));
        typePanel.setBackground(Color.WHITE);
        JLabel typeLabel = new JLabel("Transaction Type:");
        typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        typeComboBox = new JComboBox<>(new String[]{"Expense", "Income"});
        typeComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        if ("Income".equalsIgnoreCase(defaultType)) {
            typeComboBox.setSelectedItem("Income");
        } else {
            typeComboBox.setSelectedItem("Expense");
        }
        typeComboBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                loadCategoriesForCurrentType();
            }
        });
        typePanel.add(typeLabel, BorderLayout.NORTH);
        typePanel.add(typeComboBox, BorderLayout.CENTER);
        formPanel.add(typePanel);

        // 2. Category Dropdown
        JPanel categoryPanel = new JPanel(new BorderLayout(8, 4));
        categoryPanel.setBackground(Color.WHITE);
        JLabel catLabel = new JLabel("Category:");
        catLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        categoryComboBox = new JComboBox<>();
        categoryComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        categoryPanel.add(catLabel, BorderLayout.NORTH);
        categoryPanel.add(categoryComboBox, BorderLayout.CENTER);
        formPanel.add(categoryPanel);

        // 3. Description
        JPanel descPanel = new JPanel(new BorderLayout(8, 4));
        descPanel.setBackground(Color.WHITE);
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        descriptionField = new JTextField();
        descriptionField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descPanel.add(descLabel, BorderLayout.NORTH);
        descPanel.add(descriptionField, BorderLayout.CENTER);
        formPanel.add(descPanel);

        // 4. Amount
        JPanel amountPanel = new JPanel(new BorderLayout(8, 4));
        amountPanel.setBackground(Color.WHITE);
        JLabel amountLabel = new JLabel("Amount (PHP ₱):");
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        amountPanel.add(amountLabel, BorderLayout.NORTH);
        amountPanel.add(amountField, BorderLayout.CENTER);
        formPanel.add(amountPanel);

        // 5. Date Field with "Today" shortcut
        JPanel datePanel = new JPanel(new BorderLayout(8, 4));
        datePanel.setBackground(Color.WHITE);
        JLabel dateLabel = new JLabel("Date (YYYY-MM-DD):");
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel dateInputPanel = new JPanel(new BorderLayout(6, 0));
        dateInputPanel.setBackground(Color.WHITE);
        dateField = new JTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        dateField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        todayButton = new JButton("Today");
        todayButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        todayButton.setFocusable(false);
        todayButton.addActionListener(e -> dateField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))));
        dateInputPanel.add(dateField, BorderLayout.CENTER);
        dateInputPanel.add(todayButton, BorderLayout.EAST);

        datePanel.add(dateLabel, BorderLayout.NORTH);
        datePanel.add(dateInputPanel, BorderLayout.CENTER);
        formPanel.add(datePanel);

        getContentPane().add(formPanel, BorderLayout.CENTER);

        // Buttons Panel (Save & Cancel)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        buttonPanel.setBackground(new Color(245, 245, 245));
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));

        cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cancelButton.setFocusable(false);
        cancelButton.addActionListener(e -> dispose());

        saveButton = new JButton(isEdit ? "Update Transaction" : "Save Transaction");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveButton.setBackground(new Color(0, 102, 204));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusable(false);
        saveButton.addActionListener(e -> onSave());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);

        // Initial category load
        loadCategoriesForCurrentType();
    }

    private void loadCategoriesForCurrentType() {
        String selectedType = (String) typeComboBox.getSelectedItem();
        categoryComboBox.removeAllItems();

        try {
            List<Category> categories = categoryService.getCategoriesByType(selectedType);
            for (Category c : categories) {
                categoryComboBox.addItem(c);
            }
            if (categoryComboBox.getItemCount() == 0) {
                // If no categories in DB yet, add dummy prompt
                categoryComboBox.addItem(new Category(0, "No categories found (Add in Category tab)", selectedType));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Could not load categories: " + e.getMessage(),
                    "Database Notice",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void populateFields(Transaction t) {
        typeComboBox.setSelectedItem(t.getType());
        descriptionField.setText(t.getDescription());
        amountField.setText(String.format("%.2f", t.getAmount()));
        dateField.setText(t.getTransactionDate());

        // Select the matching category in the combo
        for (int i = 0; i < categoryComboBox.getItemCount(); i++) {
            Category cat = categoryComboBox.getItemAt(i);
            if (cat.getId() == t.getCategoryId() || cat.getCategoryName().equalsIgnoreCase(t.getCategoryName())) {
                categoryComboBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void onSave() {
        String type = (String) typeComboBox.getSelectedItem();
        String desc = descriptionField.getText().trim();
        String amountText = amountField.getText().trim();
        String date = dateField.getText().trim();
        Category selectedCategory = (Category) categoryComboBox.getSelectedItem();

        // Validations with Popups
        if (desc.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a description for the transaction.",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE);
            descriptionField.requestFocus();
            return;
        }

        if (amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter an amount.",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE);
            amountField.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Amount must be a positive number greater than 0.",
                        "Invalid Amount",
                        JOptionPane.WARNING_MESSAGE);
                amountField.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid numeric amount (e.g. 250.00).",
                    "Invalid Amount",
                    JOptionPane.ERROR_MESSAGE);
            amountField.requestFocus();
            return;
        }

        if (selectedCategory == null || selectedCategory.getId() <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select or create a valid category first.",
                    "Category Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (date.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a transaction date (YYYY-MM-DD).",
                    "Date Required",
                    JOptionPane.WARNING_MESSAGE);
            dateField.requestFocus();
            return;
        }

        try {
            LocalDate.parse(date);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Invalid date format! Please use YYYY-MM-DD (e.g. " + LocalDate.now() + ").",
                    "Invalid Date",
                    JOptionPane.ERROR_MESSAGE);
            dateField.requestFocus();
            return;
        }

        try {
            if (isEdit && transactionToEdit != null) {
                transactionService.updateTransaction(
                        transactionToEdit.getId(),
                        desc,
                        amount,
                        type,
                        selectedCategory.getId(),
                        date
                );
                JOptionPane.showMessageDialog(this,
                        "Transaction updated successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                transactionService.addTransaction(
                        desc,
                        amount,
                        type,
                        selectedCategory.getId(),
                        date
                );
                JOptionPane.showMessageDialog(this,
                        "Transaction added successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            }

            saved = true;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to save transaction: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
