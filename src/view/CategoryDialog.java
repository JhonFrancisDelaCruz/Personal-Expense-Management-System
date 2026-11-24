package view;

import model.Category;
import service.CategoryService;

import javax.swing.*;
import java.awt.*;

/**
 * Modal Popup Dialog for Adding and Editing Categories.
 */
public class CategoryDialog extends javax.swing.JDialog {

    private final CategoryService categoryService = new CategoryService();
    private final boolean isEdit;
    private final Category categoryToEdit;
    private boolean saved = false;

    private JTextField nameField;
    private JComboBox<String> typeComboBox;
    private JButton saveButton;
    private JButton cancelButton;

    public CategoryDialog(Frame parent, boolean isEdit, Category category) {
        super(parent, isEdit ? "Edit Category" : "Add New Category", true);
        this.isEdit = isEdit;
        this.categoryToEdit = category;

        initComponents();
        if (isEdit && category != null) {
            populateFields(category);
        }

        setSize(400, 300);
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(51, 51, 51));
        headerPanel.setPreferredSize(new Dimension(400, 50));
        headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 14));

        JLabel titleLabel = new JLabel(isEdit ? "Edit Category" : "Add New Category");
        titleLabel.setFont(new Font("Segoe UI Black", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        getContentPane().add(headerPanel, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        formPanel.setLayout(new GridLayout(2, 1, 10, 16));

        // Category Name
        JPanel namePanel = new JPanel(new BorderLayout(8, 4));
        namePanel.setBackground(Color.WHITE);
        JLabel nameLabel = new JLabel("Category Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameField = new JTextField();
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        namePanel.add(nameLabel, BorderLayout.NORTH);
        namePanel.add(nameField, BorderLayout.CENTER);
        formPanel.add(namePanel);

        // Category Type (Expense / Income)
        JPanel typePanel = new JPanel(new BorderLayout(8, 4));
        typePanel.setBackground(Color.WHITE);
        JLabel typeLabel = new JLabel("Type:");
        typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        typeComboBox = new JComboBox<>(new String[]{"Expense", "Income"});
        typeComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        typePanel.add(typeLabel, BorderLayout.NORTH);
        typePanel.add(typeComboBox, BorderLayout.CENTER);
        formPanel.add(typePanel);

        getContentPane().add(formPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        buttonPanel.setBackground(new Color(245, 245, 245));
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));

        cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cancelButton.setFocusable(false);
        cancelButton.addActionListener(e -> dispose());

        saveButton = new JButton(isEdit ? "Update Category" : "Save Category");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveButton.setBackground(new Color(0, 102, 204));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusable(false);
        saveButton.addActionListener(e -> onSave());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);
    }

    private void populateFields(Category cat) {
        nameField.setText(cat.getCategoryName());
        typeComboBox.setSelectedItem(cat.getType());
    }

    private void onSave() {
        String name = nameField.getText().trim();
        String type = (String) typeComboBox.getSelectedItem();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a category name.",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE);
            nameField.requestFocus();
            return;
        }

        try {
            if (isEdit && categoryToEdit != null) {
                categoryService.updateCategory(categoryToEdit.getId(), name, type);
                JOptionPane.showMessageDialog(this,
                        "Category updated successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                categoryService.addCategory(name, type);
                JOptionPane.showMessageDialog(this,
                        "Category added successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            }

            saved = true;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
