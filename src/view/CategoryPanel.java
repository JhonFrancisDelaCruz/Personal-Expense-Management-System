
package view;

import model.Category;
import service.CategoryService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class CategoryPanel extends javax.swing.JPanel {

    private final CategoryService categoryService = new CategoryService();
    private List<Category> currentCategoryList = new ArrayList<>();
    private JPopupMenu contextMenu;

    public CategoryPanel() {
        initComponents();
        customInit();
        refreshData();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel5 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        CategoryList = new javax.swing.JTable();
        addCategory = new javax.swing.JButton();

        setPreferredSize(new java.awt.Dimension(932, 606));

        jLabel5.setBackground(new java.awt.Color(0, 0, 51));
        jLabel5.setFont(new java.awt.Font("Segoe UI Black", 1, 24)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 51));
        jLabel5.setText("Categories");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Category List");

        CategoryList.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Category Name", "Type", "Action"
            }
        ));
        jScrollPane1.setViewportView(CategoryList);

        addCategory.setBackground(new java.awt.Color(0, 102, 204));
        addCategory.setForeground(new java.awt.Color(255, 255, 255));
        addCategory.setText("+ Add Category");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                            .addComponent(jLabel1)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(addCategory, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 872, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(34, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel5)
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(addCategory))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 386, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(100, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void customInit() {
        CategoryList.setRowHeight(30);
        CategoryList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        CategoryList.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        CategoryList.getTableHeader().setBackground(new Color(240, 240, 240));

        addCategory.addActionListener(e -> onAddCategory());

        // Context Popup Menu for Table
        contextMenu = new JPopupMenu();
        JMenuItem editItem = new JMenuItem("Edit Category");
        editItem.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        editItem.addActionListener(e -> onEditCategory());

        JMenuItem deleteItem = new JMenuItem("Delete Category");
        deleteItem.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        deleteItem.addActionListener(e -> onDeleteCategory());

        contextMenu.add(editItem);
        contextMenu.addSeparator();
        contextMenu.add(deleteItem);

        CategoryList.setComponentPopupMenu(contextMenu);

        // Double-click row to edit
        CategoryList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = CategoryList.rowAtPoint(e.getPoint());
                if (row >= 0 && row < CategoryList.getRowCount()) {
                    CategoryList.setRowSelectionInterval(row, row);
                }
                if (e.getClickCount() == 2) {
                    onEditCategory();
                }
            }
        });
    }

    private void onAddCategory() {
        Frame topFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        CategoryDialog dialog = new CategoryDialog(topFrame, false, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshData();
        }
    }

    private void onEditCategory() {
        int selectedRow = CategoryList.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= currentCategoryList.size()) {
            JOptionPane.showMessageDialog(this,
                    "Please select a category from the table to edit.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Category category = currentCategoryList.get(selectedRow);
        Frame topFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        CategoryDialog dialog = new CategoryDialog(topFrame, true, category);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshData();
        }
    }

    private void onDeleteCategory() {
        int selectedRow = CategoryList.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= currentCategoryList.size()) {
            JOptionPane.showMessageDialog(this,
                    "Please select a category from the table to delete.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Category category = currentCategoryList.get(selectedRow);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete the category: \"" + category.getCategoryName() + "\" (" + category.getType() + ")?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                categoryService.deleteCategory(category.getId());
                JOptionPane.showMessageDialog(this,
                        "Category deleted successfully!",
                        "Deleted",
                        JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        ex.getMessage(),
                        "Cannot Delete Category",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refreshData() {
        try {
            currentCategoryList = categoryService.getAllCategories();
            String[] columns = {"Category Name", "Type", "Status"};
            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int col) {
                    return false;
                }
            };

            for (Category c : currentCategoryList) {
                model.addRow(new Object[]{
                    c.getCategoryName(),
                    c.getType(),
                    "Active"
                });
            }

            CategoryList.setModel(model);

            // Color renderer for Type column
            CategoryList.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                    Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    if (value != null) {
                        if ("Income".equalsIgnoreCase(value.toString())) {
                            comp.setForeground(new Color(0, 153, 76));
                        } else {
                            comp.setForeground(new Color(204, 51, 0));
                        }
                    }
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                    return comp;
                }
            });

        } catch (Exception e) {
            currentCategoryList.clear();
            DefaultTableModel emptyModel = new DefaultTableModel(new String[]{"Category Name", "Type", "Status"}, 0);
            CategoryList.setModel(emptyModel);
        }
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable CategoryList;
    private javax.swing.JButton addCategory;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
