package view;

import components.ActionButtonEditor;
import dao.CategoryDAO;
import model.Category;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Categories extends javax.swing.JPanel {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    // Tracks displayed categories so row-index → CategoryItem works
    private List<Category> currentList = new java.util.ArrayList<>();

    public Categories() {
        initComponents();
        setupTable();
        addCategory.addActionListener(e -> openCategoryDialog(-1));
        loadCategories();
    }

    public void refreshData() {
        loadCategories();
    }

    private void loadCategories() {
        try {
            currentList = categoryDAO.getAllCategories();
            DefaultTableModel model = tableModel();
            model.setRowCount(0);
            for (Category c : currentList) {
                model.addRow(new Object[]{c.getCategoryName(), c.getType(), ""});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to load categories: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // -----------------------------------------------------------------------
    //  UI behaviour (no database code here - the backend plugs in at the TODOs)
    // -----------------------------------------------------------------------
    private DefaultTableModel tableModel() {
        return (DefaultTableModel) CategoryList.getModel();
    }

    private void setupTable() {
        CategoryList.getColumnModel().getColumn(0).setPreferredWidth(260);
        CategoryList.getColumnModel().getColumn(1).setPreferredWidth(120);
        // Keep the Edit / Delete column a fixed width so the buttons never get squeezed
        CategoryList.getColumnModel().getColumn(2).setMinWidth(160);
        CategoryList.getColumnModel().getColumn(2).setMaxWidth(160);

        // Light table polish
        CategoryList.setShowVerticalLines(false);
        CategoryList.setGridColor(new java.awt.Color(235, 237, 242));
        CategoryList.setSelectionBackground(new java.awt.Color(214, 232, 252));
        CategoryList.setSelectionForeground(java.awt.Color.BLACK);
        CategoryList.getTableHeader().setReorderingAllowed(false);
        CategoryList.getTableHeader().setBackground(new java.awt.Color(245, 246, 250));

        ActionButtonEditor.install(CategoryList, 2, this::openCategoryDialog, this::deleteCategory);
    }

    /** modelRow = -1 opens the popup empty (Add); otherwise it is pre-filled (Edit). */
    private void openCategoryDialog(int modelRow) {
        boolean editing = modelRow >= 0;
        String title = editing ? "Edit Category" : "Add Category";

        JTextField nameField = new JTextField(20);
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Expense", "Income"});
        if (editing) {
            nameField.setText(String.valueOf(tableModel().getValueAt(modelRow, 0)));
            typeBox.setSelectedItem(String.valueOf(tableModel().getValueAt(modelRow, 1)));
        }

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.add(new JLabel("Category Name"));
        form.add(nameField);
        form.add(new JLabel("Type"));
        form.add(typeBox);

        while (true) {
            int choice = JOptionPane.showConfirmDialog(this, form, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return;
            }
            String name = nameField.getText().trim();
            String type = (String) typeBox.getSelectedItem();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a category name.", title, JOptionPane.WARNING_MESSAGE);
                continue;
            }
            if (isDuplicate(name, type, modelRow)) {
                JOptionPane.showMessageDialog(this, "That category already exists.", title, JOptionPane.WARNING_MESSAGE);
                continue;
            }

            try {
                if (editing) {
                    Category existing = currentList.get(modelRow);
                    categoryDAO.update(existing.getId(), name, type);
                } else {
                    categoryDAO.insert(new Category(0, name, type));
                }
                loadCategories();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Failed to save category: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }
    }

    private boolean isDuplicate(String name, String type, int ignoreRow) {
        for (int r = 0; r < tableModel().getRowCount(); r++) {
            if (r != ignoreRow
                    && name.equalsIgnoreCase(String.valueOf(tableModel().getValueAt(r, 0)))
                    && type.equals(String.valueOf(tableModel().getValueAt(r, 1)))) {
                return true;
            }
        }
        return false;
    }

    private void deleteCategory(int modelRow) {
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete this category?", "Delete Category",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                Category existing = currentList.get(modelRow);
                if (categoryDAO.isUsedByTransactions(existing.getId())) {
                    JOptionPane.showMessageDialog(this,
                            "Cannot delete a category that still has transactions.",
                            "Delete Category", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                categoryDAO.delete(existing.getId());
                loadCategories();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Failed to delete category: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    @SuppressWarnings("unchecked")
    private void initComponents() {

        jLabel1      = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        CategoryList = new javax.swing.JTable();
        addCategory  = new javax.swing.JButton();
        jLabel2      = new javax.swing.JLabel();

        // ---- Header label ----
        jLabel2.setFont(new java.awt.Font("Segoe UI Black", 1, 18));
        jLabel2.setText("Categories");

        // ---- Section label ----
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14));
        jLabel1.setText("Category List");

        // ---- Add button ----
        addCategory.setBackground(new java.awt.Color(0, 102, 204));
        addCategory.setForeground(java.awt.Color.WHITE);
        addCategory.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        addCategory.setText("+ Add Category");
        addCategory.setFocusPainted(false);
        addCategory.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        // ---- Table ----
        CategoryList.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"Category Name", "Type", "Actions"}
        ) {
            final boolean[] canEdit = {false, false, true};
            @Override
            public boolean isCellEditable(int row, int col) { return canEdit[col]; }
        });
        CategoryList.setRowHeight(36);
        CategoryList.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        CategoryList.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        CategoryList.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        jScrollPane1.setViewportView(CategoryList);
        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(225, 228, 235), 1));

        // ---- Layout ----
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jScrollPane1)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(addCategory, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(24, 24, 24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabel2)
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(addCategory, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 480, Short.MAX_VALUE)
                .addGap(24, 24, 24))
        );
    }

    private javax.swing.JTable       CategoryList;
    private javax.swing.JButton      addCategory;
    private javax.swing.JLabel       jLabel1;
    private javax.swing.JLabel       jLabel2;
    private javax.swing.JScrollPane  jScrollPane1;
}
