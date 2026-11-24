package view;

import javax.swing.*;
import java.awt.*;
import java.util.prefs.Preferences;

/**
 * Modal Popup Dialog for Configuring the Monthly Budget.
 */
public class BudgetDialog extends javax.swing.JDialog {

    private static final String PREF_BUDGET_KEY = "monthly_budget_amount";
    private static final double DEFAULT_BUDGET = 8000.0;

    private boolean saved = false;
    private JTextField budgetField;
    private JButton saveButton;
    private JButton cancelButton;

    public BudgetDialog(Frame parent) {
        super(parent, "Set Monthly Budget", true);
        initComponents();
        setSize(380, 240);
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    public static double getMonthlyBudget() {
        Preferences prefs = Preferences.userNodeForPackage(BudgetDialog.class);
        return prefs.getDouble(PREF_BUDGET_KEY, DEFAULT_BUDGET);
    }

    public static void setMonthlyBudget(double amount) {
        Preferences prefs = Preferences.userNodeForPackage(BudgetDialog.class);
        prefs.putDouble(PREF_BUDGET_KEY, amount);
    }

    private void initComponents() {
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(51, 51, 51));
        headerPanel.setPreferredSize(new Dimension(380, 50));
        headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 14));

        JLabel titleLabel = new JLabel("Monthly Budget Settings");
        titleLabel.setFont(new Font("Segoe UI Black", Font.BOLD, 15));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        getContentPane().add(headerPanel, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new BorderLayout(10, 8));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel label = new JLabel("Enter Monthly Budget Limit (PHP ₱):");
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(label, BorderLayout.NORTH);

        budgetField = new JTextField(String.format("%.2f", getMonthlyBudget()));
        budgetField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(budgetField, BorderLayout.CENTER);

        getContentPane().add(formPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        buttonPanel.setBackground(new Color(245, 245, 245));
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));

        cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cancelButton.setFocusable(false);
        cancelButton.addActionListener(e -> dispose());

        saveButton = new JButton("Save Budget");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveButton.setBackground(new Color(0, 102, 204));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusable(false);
        saveButton.addActionListener(e -> onSave());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);
    }

    private void onSave() {
        String text = budgetField.getText().trim();
        try {
            double amount = Double.parseDouble(text);
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Budget limit must be greater than zero.",
                        "Invalid Budget",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            setMonthlyBudget(amount);
            saved = true;
            JOptionPane.showMessageDialog(this,
                    "Monthly budget set to ₱" + String.format("%,.2f", amount) + "!",
                    "Budget Updated",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid numeric value.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
