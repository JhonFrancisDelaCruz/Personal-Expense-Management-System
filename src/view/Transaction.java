package view;

import java.awt.Frame;
import java.awt.Window;
import javax.swing.SwingUtilities;



public class Transaction extends javax.swing.JPanel {
    private javax.swing.table.TableRowSorter<javax.swing.table.TableModel> sorter;
    private final dao.TransactionDAO transactionDAO = new dao.TransactionDAO();
    /** Parallel list: model-row index -> database transaction id */
    private final java.util.List<Integer> rowIds = new java.util.ArrayList<>();

    public Transaction() {
        initComponents();
        setupTable();
        setupFilters();
        AddTransaction.addActionListener(e -> openTransactionDialog(-1));
        loadTransactions();
    }

    public void refreshData() {
        loadTransactions();
    }

    private void loadTransactions() {
        try {
            javax.swing.table.DefaultTableModel model = tableModel();
            model.setRowCount(0);
            rowIds.clear();
            java.util.List<model.Transaction> list = transactionDAO.getAll();
            javax.swing.DefaultComboBoxModel<String> catModel =
                    (javax.swing.DefaultComboBoxModel<String>) Category.getModel();
            // keep "All Categories" if present
            java.util.Set<String> seen = new java.util.HashSet<>();
            for (int i = 0; i < catModel.getSize(); i++) {
                seen.add(catModel.getElementAt(i));
            }
            for (model.Transaction t : list) {
                model.addRow(new Object[]{
                    t.getTransactionDate() != null ? t.getTransactionDate().toString() : "",
                    t.getDescription(),
                    t.getCategoryName(),
                    t.getType(),
                    String.format("\u20b1%,.2f", t.getAmount()),
                    ""
                });
                rowIds.add(t.getId());
                if (t.getCategoryName() != null && !seen.contains(t.getCategoryName())) {
                    catModel.addElement(t.getCategoryName());
                    seen.add(t.getCategoryName());
                }
            }
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to load transactions: " + ex.getMessage(),
                    "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    // -----------------------------------------------------------------------
    //  UI behaviour (no database code here - the backend plugs in at the TODOs)
    // -----------------------------------------------------------------------
    private javax.swing.table.DefaultTableModel tableModel() {
        return (javax.swing.table.DefaultTableModel) jTable1.getModel();
    }

    private void setupTable() {
        int[] widths = {95, 240, 140, 85, 110, 160};
        for (int i = 0; i < widths.length; i++) {
            jTable1.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        // Keep the Edit / Delete column a fixed width so the buttons never get squeezed
        jTable1.getColumnModel().getColumn(5).setMinWidth(160);
        jTable1.getColumnModel().getColumn(5).setMaxWidth(160);

        // Light table polish
        jTable1.setShowVerticalLines(false);
        jTable1.setGridColor(new java.awt.Color(235, 237, 242));
        jTable1.setSelectionBackground(new java.awt.Color(214, 232, 252));
        jTable1.setSelectionForeground(java.awt.Color.BLACK);
        jTable1.getTableHeader().setReorderingAllowed(false);
        jTable1.getTableHeader().setBackground(new java.awt.Color(245, 246, 250));

        sorter = new javax.swing.table.TableRowSorter<>(jTable1.getModel());
        jTable1.setRowSorter(sorter);

        components.ActionButtonEditor.install(jTable1, 5, this::openTransactionDialog, this::deleteTransaction);
    }

    private void setupFilters() {
        searchbar.addCaretListener(e -> applyFilters());
        Category.addActionListener(e -> applyFilters());
        Type.addActionListener(e -> applyFilters());
    }

    private void applyFilters() {
        java.util.List<javax.swing.RowFilter<Object, Object>> filters = new java.util.ArrayList<>();

        String query = searchbar.getText().trim();
        if (!query.isEmpty()) {
            filters.add(javax.swing.RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(query), 0, 1, 2, 3, 4));
        }
        String cat = (String) Category.getSelectedItem();
        if (cat != null && !cat.startsWith("All")) {
            filters.add(javax.swing.RowFilter.regexFilter("^" + java.util.regex.Pattern.quote(cat) + "$", 2));
        }
        String type = (String) Type.getSelectedItem();
        if (type != null && !type.startsWith("All")) {
            filters.add(javax.swing.RowFilter.regexFilter("^" + java.util.regex.Pattern.quote(type) + "$", 3));
        }
        sorter.setRowFilter(filters.isEmpty() ? null : javax.swing.RowFilter.andFilter(filters));
    }

    private String cellText(int modelRow, int col) {
        Object v = tableModel().getValueAt(modelRow, col);
        return v == null ? "" : v.toString();
    }

    /** modelRow = -1 opens the popup empty (Add); otherwise it is pre-filled (Edit). */
    private void openTransactionDialog(int modelRow) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        components.AddTransaction dialog = new components.AddTransaction(
                owner instanceof Frame ? (Frame) owner : null, true);

        if (modelRow >= 0) {
            String rawAmount = cellText(modelRow, 4).replace("₱", "").replace(",", "").replace(" ", "").trim();
            dialog.setValues(cellText(modelRow, 3), cellText(modelRow, 1), cellText(modelRow, 2),
                    rawAmount, cellText(modelRow, 0));
        }
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);   // modal: continues here once the popup closes

        if (!dialog.isSaved()) {
            return;
        }

        try {
            if (modelRow >= 0) {
                int id = rowIds.get(modelRow);
                model.Transaction existing = transactionDAO.getById(id);
                if (existing == null) {
                    throw new Exception("Transaction not found.");
                }
                model.Transaction updated = new model.Transaction(
                        id,
                        dialog.getDescriptionText(),
                        dialog.getAmountValue(),
                        dialog.getTransactionType(),
                        dialog.getCategoryId(),
                        dialog.getCategoryText(),
                        java.time.LocalDate.parse(dialog.getDateText())
                );
                transactionDAO.update(updated);
            } else {
                int newId = transactionDAO.insert(new model.Transaction(
                        dialog.getDescriptionText(),
                        dialog.getAmountValue(),
                        dialog.getTransactionType(),
                        dialog.getCategoryId(),
                        java.time.LocalDate.parse(dialog.getDateText())
                ));
                if (newId < 0) {
                    throw new Exception("Insert failed.");
                }
            }
            loadTransactions();
            addCategoryToFilter(dialog.getCategoryText());
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to save transaction: " + ex.getMessage(),
                    "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addCategoryToFilter(String name) {
        javax.swing.DefaultComboBoxModel<String> model = (javax.swing.DefaultComboBoxModel<String>) Category.getModel();
        if (model.getIndexOf(name) < 0) {
            model.addElement(name);
        }
    }

    private void deleteTransaction(int modelRow) {
        int choice = javax.swing.JOptionPane.showConfirmDialog(this,
                "Delete this transaction?", "Delete Transaction",
                javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.WARNING_MESSAGE);
        if (choice == javax.swing.JOptionPane.YES_OPTION) {
            try {
                int id = rowIds.get(modelRow);
                transactionDAO.delete(id);
                loadTransactions();
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Failed to delete: " + ex.getMessage(),
                        "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jLabel1    = new javax.swing.JLabel();
        AddTransaction = new javax.swing.JButton();
        jPanel1    = new javax.swing.JPanel();
        searchbar  = new javax.swing.JTextField();
        Category   = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1    = new javax.swing.JTable();
        jLabel2    = new javax.swing.JLabel();
        Type       = new javax.swing.JComboBox<>();
        jLabel3    = new javax.swing.JLabel();

        // ---- Header label ----
        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 18));
        jLabel1.setText("Transactions");

        // ---- Add button ----
        AddTransaction.setBackground(new java.awt.Color(0, 168, 84));
        AddTransaction.setForeground(java.awt.Color.WHITE);
        AddTransaction.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        AddTransaction.setText("+ Add Transaction");
        AddTransaction.setFocusPainted(false);
        AddTransaction.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        // ---- Inner card panel ----
        jPanel1.setBackground(java.awt.Color.WHITE);

        // ---- Filters ----
        Category.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"All Categories"}));
        Type.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"All Types", "Income", "Expense"}));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 13));
        jLabel2.setText("Category:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 13));
        jLabel3.setText("Type:");

        // ---- Table ----
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"Date", "Description", "Category", "Type", "Amount", "Actions"}
        ) {
            final boolean[] canEdit = {false, false, false, false, false, true};
            @Override
            public boolean isCellEditable(int row, int col) { return canEdit[col]; }
        });
        jTable1.setRowHeight(36);
        jTable1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        jTable1.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        jTable1.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        jScrollPane1.setViewportView(jTable1);
        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(225, 228, 235), 1));

        // ---- Inner panel layout ----
        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(searchbar, 120, 200, Short.MAX_VALUE)
                        .addGap(16, 16, 16)
                        .addComponent(jLabel2)
                        .addGap(6, 6, 6)
                        .addComponent(Category, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(16, 16, 16)
                        .addComponent(jLabel3)
                        .addGap(6, 6, 6)
                        .addComponent(Type, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(24, 24, 24))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(searchbar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(Category, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(Type, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 420, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        // ---- Outer layout ----
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(AddTransaction)
                .addGap(24, 24, 24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(AddTransaction))
                .addGap(14, 14, 14)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(14, 14, 14))
        );
    }

    // -----------------------------------------------------------------------
    //  Variables
    // -----------------------------------------------------------------------
    private javax.swing.JButton          AddTransaction;
    private javax.swing.JComboBox<String> Category;
    private javax.swing.JComboBox<String> Type;
    private javax.swing.JLabel           jLabel1;
    private javax.swing.JLabel           jLabel2;
    private javax.swing.JLabel           jLabel3;
    private javax.swing.JPanel           jPanel1;
    private javax.swing.JScrollPane      jScrollPane1;
    private javax.swing.JTable           jTable1;
    private javax.swing.JTextField       searchbar;
}
