
package view;

import components.Sidebar;
import database.DatabaseConnection;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainFrame.class.getName());
    
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private Sidebar sidebar;

    private DashboardPanel dashboardPanel;
    private TransactionPanel transactionPanel;
    private CategoryPanel categoryPanel;
    private ReportsPanel reportsPanel;

    public MainFrame() {
        initComponents();
        setTitle("OutFlow - Personal Expense Management System");
        setSize(1180, 760);
        setMinimumSize(new Dimension(1080, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initApplication();
    }

    private void initApplication() {
        getContentPane().setLayout(new BorderLayout());

        // Sidebar
        sidebar = new Sidebar();
        getContentPane().add(sidebar, BorderLayout.WEST);

        // Content Area with CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Color.WHITE);

        dashboardPanel = new DashboardPanel();
        transactionPanel = new TransactionPanel();
        categoryPanel = new CategoryPanel();
        reportsPanel = new ReportsPanel();

        contentPanel.add(wrapInScrollPane(dashboardPanel), "DASHBOARD");
        contentPanel.add(wrapInScrollPane(transactionPanel), "TRANSACTION");
        contentPanel.add(wrapInScrollPane(categoryPanel), "CATEGORY");
        contentPanel.add(wrapInScrollPane(reportsPanel), "REPORTS");

        getContentPane().add(contentPanel, BorderLayout.CENTER);

        // Wire navigation
        sidebar.setNavigationListener(this::showPage);

        // Callback from dashboard "View All Transactions"
        dashboardPanel.setViewAllTransactionsCallback(() -> {
            showPage("TRANSACTION");
            sidebar.setActiveButton("TRANSACTION");
        });

        // Show dashboard by default
        showPage("DASHBOARD");
    }

    private JScrollPane wrapInScrollPane(JPanel panel) {
        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        return scrollPane;
    }

    public void showPage(String page) {
        cardLayout.show(contentPanel, page);
        switch (page.toUpperCase()) {
            case "DASHBOARD":
                dashboardPanel.refreshData();
                break;
            case "TRANSACTION":
                transactionPanel.refreshData();
                break;
            case "CATEGORY":
                categoryPanel.refreshData();
                break;
            case "REPORTS":
                reportsPanel.refreshData();
                break;
        }
    }

    private void checkDatabaseStatus() {
        boolean connected = DatabaseConnection.testConnection();
        if (!connected) {
            JOptionPane.showMessageDialog(
                this,
                "<html><body style='width: 340px; font-family: Segoe UI, sans-serif;'>"
                + "<h3 style='color: #0066cc; margin-top: 0;'>Welcome to OutFlow Expense Manager!</h3>"
                + "<p><b>Database Status:</b> <span style='color: #cc3300;'>Not Connected</span></p>"
                + "<p>To connect your database when ready:</p>"
                + "<ol>"
                + "<li>Start <b>MySQL</b> in your <b>XAMPP Control Panel</b>.</li>"
                + "<li>Import <code>database/personal_expense_db.sql</code> in phpMyAdmin.</li>"
                + "<li>Ensure <code>mysql-connector-j.jar</code> is added to Libraries in NetBeans.</li>"
                + "</ol>"
                + "<p style='color: #555555;'><i>You can switch tabs and explore the UI now. Once XAMPP is started, data will automatically persist to MySQL.</i></p>"
                + "</body></html>",
                "Database Setup Notice",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
       
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

     
        java.awt.EventQueue.invokeLater(() -> new MainFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
