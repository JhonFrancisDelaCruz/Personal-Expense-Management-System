package view;

import components.*;
import java.awt.CardLayout;
import java.awt.BorderLayout;

public class MainFrame extends javax.swing.JFrame {

private final Sidebar sidebar;
private final Header header;

private final Dashboard dashboard;
private final Transaction transaction;
private final Categories category;
private final BudgetSavings budgetSavings;
private final Reports reports;

private final CardLayout cardLayout;
private javax.swing.JPanel contentPanel;

public MainFrame() {
    initComponents();

    // The generated layout pins mainPanel to a fixed width; let it follow the window size instead
    getContentPane().removeAll();
    getContentPane().setLayout(new BorderLayout());
    getContentPane().add(mainPanel, BorderLayout.CENTER);

    // Initialize components
    sidebar = new Sidebar();
    header = new Header();

    dashboard = new Dashboard();
    transaction = new Transaction();
    category = new Categories();
    budgetSavings = new BudgetSavings();
    reports = new Reports();

    // When Dashboard (or others) save data, refresh related pages immediately
    dashboard.setOnDataChanged(() -> {
        transaction.refreshData();
        reports.refreshData();
        budgetSavings.refreshData();
    });

    // Initialize CardLayout
    cardLayout = new CardLayout();
    contentPanel = new javax.swing.JPanel(cardLayout);
    contentPanel.setBackground(new java.awt.Color(245, 246, 250));

    // Add pages to CardLayout wrapped in responsive smooth scrollpanes
    contentPanel.add(wrapInScrollPane(dashboard), "Dashboard");
    contentPanel.add(wrapInScrollPane(transaction), "Transactions");
    contentPanel.add(wrapInScrollPane(category), "Categories");
    contentPanel.add(wrapInScrollPane(budgetSavings), "Budget");
    contentPanel.add(wrapInScrollPane(reports), "Reports");

    // Sidebar navigation
    sidebar.getDashboardButton().addActionListener(e ->
            showPage("Dashboard"));

    sidebar.getTransactionsButton().addActionListener(e ->
            showPage("Transactions"));

    sidebar.getBudgetSavingsButton().addActionListener(e ->
            showPage("Budget"));

    sidebar.getCategoriesButton().addActionListener(e ->
            showPage("Categories"));

    sidebar.getReportsButton().addActionListener(e ->
            showPage("Reports"));

    // Main layout
    mainPanel.setLayout(new BorderLayout());
    mainPanel.setBackground(new java.awt.Color(245, 246, 250));

    mainPanel.add(header, BorderLayout.NORTH);
    mainPanel.add(sidebar, BorderLayout.WEST);
    mainPanel.add(contentPanel, BorderLayout.CENTER);

    // Default page
    showPage("Dashboard");

    // Window settings
    setTitle("OutFlow - Expense Management System");
    setResizable(true);
    setSize(1280, 800);
    setMinimumSize(new java.awt.Dimension(960, 640));
    setLocationRelativeTo(null);

    revalidate();
    repaint();
}

private javax.swing.JScrollPane wrapInScrollPane(javax.swing.JPanel panel) {
    javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(panel);
    scroll.setBorder(null);
    scroll.getVerticalScrollBar().setUnitIncrement(16);
    scroll.getHorizontalScrollBar().setUnitIncrement(16);
    scroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    scroll.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
    return scroll;
}

// Switch pages and update header title + refresh live data
private void showPage(String name) {
    cardLayout.show(contentPanel, name);
    header.setTitle(name);
    sidebar.setActiveButton(name);
    try {
        if ("Dashboard".equals(name)) {
            dashboard.refreshData();
        } else if ("Transactions".equals(name)) {
            transaction.refreshData();
        } else if ("Budget".equals(name)) {
            budgetSavings.refreshData();
        } else if ("Categories".equals(name)) {
            category.refreshData();
        } else if ("Reports".equals(name)) {
            reports.refreshData();
        }
    } catch (Exception ex) {
        javax.swing.JOptionPane.showMessageDialog(this,
                "Failed to refresh " + name + ": " + ex.getMessage(),
                "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        mainPanel.setBackground(new java.awt.Color(204, 204, 204));

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1280, Short.MAX_VALUE)
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 800, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> new MainFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel mainPanel;
    // End of variables declaration//GEN-END:variables
}
