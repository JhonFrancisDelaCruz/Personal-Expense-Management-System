package components;

public class Sidebar extends javax.swing.JPanel {

    private static final java.awt.Color BASE   = new java.awt.Color(102, 102, 102);
    private static final java.awt.Color HOVER  = new java.awt.Color(128, 128, 128);
    private static final java.awt.Color ACTIVE = new java.awt.Color(0, 102, 204);

    private javax.swing.JButton activeButton;

    public Sidebar() {
        initComponents();
        for (javax.swing.JButton b : new javax.swing.JButton[]{Dashboard, Transactions, BudgetSavings, Catagories, Reports, Logout}) {
            styleNavButton(b);
        }
    }

    /** Flat sidebar button: light text, left padding, hover + active colors. */
    private void styleNavButton(final javax.swing.JButton b) {
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBackground(BASE);
        b.setForeground(java.awt.Color.WHITE);
        b.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        b.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 18, 0, 8));
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                if (b != activeButton) b.setBackground(HOVER);
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                if (b != activeButton) b.setBackground(BASE);
            }
        });
    }

    /** Highlights the button of the page being shown (names match MainFrame's showPage). */
    public void setActiveButton(String name) {
        javax.swing.JButton target = null;
        if ("Dashboard".equals(name))         target = Dashboard;
        else if ("Transactions".equals(name)) target = Transactions;
        else if ("Budget".equals(name))       target = BudgetSavings;
        else if ("Categories".equals(name))   target = Catagories;
        else if ("Reports".equals(name))      target = Reports;

        activeButton = target;
        for (javax.swing.JButton b : new javax.swing.JButton[]{Dashboard, Transactions, BudgetSavings, Catagories, Reports}) {
            b.setBackground(b == activeButton ? ACTIVE : BASE);
        }
    }

    public javax.swing.JButton getDashboardButton() {
        return Dashboard;
    }

    public javax.swing.JButton getTransactionsButton() {
        return Transactions;
    }

    public javax.swing.JButton getBudgetSavingsButton() {
        return BudgetSavings;
    }

    public javax.swing.JButton getCategoriesButton() {
        return Catagories;
    }

    public javax.swing.JButton getReportsButton() {
        return Reports;
    }

    public javax.swing.JButton getLogoutButton() {
        return Logout;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        Dashboard = new javax.swing.JButton();
        Transactions = new javax.swing.JButton();
        BudgetSavings = new javax.swing.JButton();
        Catagories = new javax.swing.JButton();
        Reports = new javax.swing.JButton();
        Logout = new javax.swing.JButton();

        setBackground(new java.awt.Color(102, 102, 102));

        jPanel1.setBackground(new java.awt.Color(102, 102, 102));
        jPanel1.setLayout(new java.awt.GridLayout(5, 1, 0, 2));

        Dashboard.setBackground(new java.awt.Color(102, 102, 102));
        Dashboard.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Dashboard.setForeground(new java.awt.Color(255, 255, 255));
        Dashboard.setText("Dashboard");
        Dashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        Dashboard.addActionListener(this::DashboardActionPerformed);
        jPanel1.add(Dashboard);

        Transactions.setBackground(new java.awt.Color(102, 102, 102));
        Transactions.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Transactions.setForeground(new java.awt.Color(255, 255, 255));
        Transactions.setText("Transactions");
        Transactions.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        Transactions.addActionListener(this::TransactionsActionPerformed);
        jPanel1.add(Transactions);

        BudgetSavings.setBackground(new java.awt.Color(102, 102, 102));
        BudgetSavings.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        BudgetSavings.setForeground(new java.awt.Color(255, 255, 255));
        BudgetSavings.setText("Budget & Savings");
        BudgetSavings.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        BudgetSavings.addActionListener(this::BudgetSavingsActionPerformed);
        jPanel1.add(BudgetSavings);

        Catagories.setBackground(new java.awt.Color(102, 102, 102));
        Catagories.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Catagories.setForeground(new java.awt.Color(255, 255, 255));
        Catagories.setText("Categories");
        Catagories.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        Catagories.addActionListener(this::CatagoriesActionPerformed);
        jPanel1.add(Catagories);

        Reports.setBackground(new java.awt.Color(102, 102, 102));
        Reports.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Reports.setForeground(new java.awt.Color(255, 255, 255));
        Reports.setText("Reports");
        Reports.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        Reports.addActionListener(this::ReportsActionPerformed);
        jPanel1.add(Reports);

        Logout.setBackground(new java.awt.Color(102, 102, 102));
        Logout.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Logout.setForeground(new java.awt.Color(255, 255, 255));
        Logout.setText("Logout");
        Logout.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        Logout.addActionListener(this::LogoutActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(Logout, javax.swing.GroupLayout.DEFAULT_SIZE, 198, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 354, Short.MAX_VALUE)
                .addComponent(Logout, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void TransactionsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TransactionsActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TransactionsActionPerformed

    private void DashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DashboardActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_DashboardActionPerformed

    private void BudgetSavingsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BudgetSavingsActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BudgetSavingsActionPerformed

    private void ReportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ReportsActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ReportsActionPerformed

    private void LogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LogoutActionPerformed
        int choice = javax.swing.JOptionPane.showConfirmDialog(this,
                "Exit OutFlow?", "Logout", javax.swing.JOptionPane.YES_NO_OPTION);
        if (choice == javax.swing.JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }//GEN-LAST:event_LogoutActionPerformed

    private void CatagoriesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CatagoriesActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_CatagoriesActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BudgetSavings;
    private javax.swing.JButton Catagories;
    private javax.swing.JButton Dashboard;
    private javax.swing.JButton Logout;
    private javax.swing.JButton Reports;
    private javax.swing.JButton Transactions;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
