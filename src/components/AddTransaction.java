
package components;

import dao.CategoryDAO;
import model.Category;
import java.awt.Color;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.*;

public class AddTransaction extends javax.swing.JDialog {

    private String selectedType = "Expense";
    private boolean saved = false;

    private static final Color INCOME_COLOR = new Color(0, 102, 51);
    private static final Color EXPENSE_COLOR = new Color(0, 102, 153);

    public AddTransaction(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setLocationRelativeTo(parent);
        setTransactionType("Expense");
        date.setText(LocalDate.now().toString());
    }

    private void setTransactionType(String type) {
        selectedType = type.equalsIgnoreCase("Income") ? "Income" : "Expense";

        income.setBackground(selectedType.equals("Income") ? INCOME_COLOR : Color.LIGHT_GRAY);
        expence.setBackground(selectedType.equals("Expense") ? EXPENSE_COLOR : Color.LIGHT_GRAY);

        income.setForeground(selectedType.equals("Income") ? Color.WHITE : Color.BLACK);
        expence.setForeground(selectedType.equals("Expense") ? Color.WHITE : Color.BLACK);

        loadCategories(selectedType);
    }

    private void loadCategories(String type) {
        category.removeAllItems();

        try {
            for (Category item : new CategoryDAO().getCategoriesByType(type)) {
                category.addItem(item);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to load categories: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onSave() {
        String desc = description.getText().trim();
        String amountText = amount.getText().trim();
        String dateText = date.getText().trim();

        if (desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a description.");
            description.requestFocus();
            return;
        }

        if (category.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a category.");
            category.requestFocus();
            return;
        }

        try {
            BigDecimal value = new BigDecimal(amountText);

            if (value.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be greater than zero.");
                amount.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount.");
            amount.requestFocus();
            return;
        }

        try {
            LocalDate.parse(dateText);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid date (YYYY-MM-DD).");
            date.requestFocus();
            return;
        }

        saved = true;
        dispose();
    }

    public int getCategoryId() {
        Category selected = (Category) category.getSelectedItem();
        return selected != null ? selected.getId() : -1;
    }

    public String getCategoryText() {
        Category selected = (Category) category.getSelectedItem();
        return selected != null ? selected.getCategoryName() : "";
    }

    public String getTransactionType() {
        return selectedType;
    }

    public String getDescriptionText() {
        return description.getText().trim();
    }

    public String getDateText() {
        return date.getText().trim();
    }

    public BigDecimal getAmountValue() {
        return new BigDecimal(amount.getText().trim());
    }

    public boolean isSaved() {
        return saved;
    }

    public void setValues(String type, String desc, String cat, String amountText, String dateText) {
        setTransactionType(type);
        description.setText(desc);
        amount.setText(amountText);
        date.setText(dateText);

        for (int i = 0; i < category.getItemCount(); i++) {
            Category item = category.getItemAt(i);

            if (item.getCategoryName().equalsIgnoreCase(cat)) {
                category.setSelectedIndex(i);
                break;
            }
        }
    }

    private void incomeActionPerformed(java.awt.event.ActionEvent evt) {
        setTransactionType("Income");
    }

    private void expenceActionPerformed(java.awt.event.ActionEvent evt) {
        setTransactionType("Expense");
    }

    private void amountActionPerformed(java.awt.event.ActionEvent evt) {
        date.requestFocusInWindow();
    }

    private void dateActionPerformed(java.awt.event.ActionEvent evt) {
        onSave();
    }

    private void saveTransactionActionPerformed(java.awt.event.ActionEvent evt) {
        onSave();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        expence = new javax.swing.JButton();
        income = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        description = new javax.swing.JTextField();
        amount = new javax.swing.JTextField();
        date = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        saveTransaction = new javax.swing.JButton();
        category = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 14));
        jLabel1.setText("Add Transaction");

        expence.setBackground(new java.awt.Color(0, 102, 153));
        expence.setFont(new java.awt.Font("Segoe UI", 1, 12));
        expence.setForeground(new java.awt.Color(255, 255, 255));
        expence.setText("Expense");
        expence.addActionListener(this::expenceActionPerformed);

        income.setBackground(new java.awt.Color(0, 102, 51));
        income.setFont(new java.awt.Font("Segoe UI", 1, 12));
        income.setForeground(new java.awt.Color(255, 255, 255));
        income.setText("Income");
        income.addActionListener(this::incomeActionPerformed);

        jLabel2.setText("Transaction Type");

        amount.addActionListener(this::amountActionPerformed);
        date.addActionListener(this::dateActionPerformed);

        jLabel3.setText("Description");
        jLabel4.setText("Category");
        jLabel5.setText("Amount (₱)");
        jLabel6.setText("Date");

        saveTransaction.setBackground(new java.awt.Color(0, 153, 0));
        saveTransaction.setFont(new java.awt.Font("Segoe UI", 1, 12));
        saveTransaction.setForeground(new java.awt.Color(255, 255, 255));
        saveTransaction.setText("Save transaction");
        saveTransaction.addActionListener(this::saveTransactionActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);

        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(date)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 196, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(income, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(expence, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(amount)
                    .addComponent(description)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(saveTransaction, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(category, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(29, Short.MAX_VALUE))
        );

        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(3, 3, 3)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(income)
                    .addComponent(expence))
                .addGap(21, 21, 21)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(description, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(category, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(amount, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(date, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(saveTransaction, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(24, Short.MAX_VALUE)));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);

        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>

    // Variables declaration
    private javax.swing.JTextField amount;
    private javax.swing.JComboBox<Category> category;
    private javax.swing.JTextField date;
    private javax.swing.JTextField description;
    private javax.swing.JButton expence;
    private javax.swing.JButton income;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JButton saveTransaction;
    // End of variables declaration

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            AddTransaction dialog = new AddTransaction(new JFrame(), true);
            dialog.setVisible(true);
            System.exit(0);
        });
    }
}
