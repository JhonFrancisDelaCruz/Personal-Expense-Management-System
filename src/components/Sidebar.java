package components;

import javax.swing.BoxLayout;
import javax.swing.JButton;

public class Sidebar extends javax.swing.JPanel {

    public interface NavigationListener {
        void onNavigate(String page);
    }

    private NavigationListener navigationListener;

    public Sidebar() {
        initComponents();
        setActiveButton("DASHBOARD");
    }

    public void setNavigationListener(NavigationListener listener) {
        this.navigationListener = listener;
    }

    public void setActiveButton(String page) {
        java.awt.Color defaultBg = new java.awt.Color(0, 0, 0);
        java.awt.Color activeBg = new java.awt.Color(0, 102, 204);

        dashboard.setBackground("DASHBOARD".equalsIgnoreCase(page) ? activeBg : defaultBg);
        transaction.setBackground("TRANSACTION".equalsIgnoreCase(page) ? activeBg : defaultBg);
        category.setBackground("CATEGORY".equalsIgnoreCase(page) ? activeBg : defaultBg);
        reports.setBackground("REPORTS".equalsIgnoreCase(page) ? activeBg : defaultBg);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        dashboard = new javax.swing.JButton();
        transaction = new javax.swing.JButton();
        category = new javax.swing.JButton();
        reports = new javax.swing.JButton();
        Logout = new javax.swing.JButton();

        setBackground(new java.awt.Color(0, 0, 0));

        jPanel2.setBackground(new java.awt.Color(51, 51, 51));

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("OutFlow");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addContainerGap())
        );

        jPanel1.setBackground(new java.awt.Color(0, 0, 0));
        jPanel1.setLayout(new java.awt.GridLayout(5, 1, 0, 2));

        dashboard.setBackground(new java.awt.Color(0, 0, 0));
        dashboard.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        dashboard.setForeground(new java.awt.Color(255, 255, 255));
        dashboard.setText("Dashboard");
        dashboard.setFocusable(false);
        dashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        dashboard.addActionListener(this::dashboardActionPerformed);
        jPanel1.add(dashboard);

        transaction.setBackground(new java.awt.Color(0, 0, 0));
        transaction.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        transaction.setForeground(new java.awt.Color(255, 255, 255));
        transaction.setText("Transaction");
        transaction.setFocusable(false);
        transaction.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        transaction.addActionListener(this::transactionActionPerformed);
        jPanel1.add(transaction);

        category.setBackground(new java.awt.Color(0, 0, 0));
        category.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        category.setForeground(new java.awt.Color(255, 255, 255));
        category.setText("Category");
        category.setFocusable(false);
        category.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        category.addActionListener(this::categoryActionPerformed);
        jPanel1.add(category);

        reports.setBackground(new java.awt.Color(0, 0, 0));
        reports.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        reports.setForeground(new java.awt.Color(255, 255, 255));
        reports.setText("Reports");
        reports.setFocusable(false);
        reports.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        reports.addActionListener(this::reportsActionPerformed);
        jPanel1.add(reports);

        Logout.setBackground(new java.awt.Color(0, 0, 0));
        Logout.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Logout.setForeground(new java.awt.Color(255, 255, 255));
        Logout.setText("Logout");
        Logout.setFocusable(false);
        Logout.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        Logout.addActionListener(this::LogoutActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(Logout, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 313, Short.MAX_VALUE)
                .addComponent(Logout, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void dashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_dashboardActionPerformed
        setActiveButton("DASHBOARD");
        if (navigationListener != null) {
            navigationListener.onNavigate("DASHBOARD");
        }
    }//GEN-LAST:event_dashboardActionPerformed

    private void transactionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_transactionActionPerformed
        setActiveButton("TRANSACTION");
        if (navigationListener != null) {
            navigationListener.onNavigate("TRANSACTION");
        }
    }//GEN-LAST:event_transactionActionPerformed

    private void categoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_categoryActionPerformed
        setActiveButton("CATEGORY");
        if (navigationListener != null) {
            navigationListener.onNavigate("CATEGORY");
        }
    }//GEN-LAST:event_categoryActionPerformed

    private void reportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_reportsActionPerformed
        setActiveButton("REPORTS");
        if (navigationListener != null) {
            navigationListener.onNavigate("REPORTS");
        }
    }//GEN-LAST:event_reportsActionPerformed

    private void LogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LogoutActionPerformed
        int confirm = javax.swing.JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to exit OutFlow Expense Manager?",
            "Exit Application",
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }//GEN-LAST:event_LogoutActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Logout;
    private javax.swing.JButton category;
    private javax.swing.JButton dashboard;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JButton reports;
    private javax.swing.JButton transaction;
    // End of variables declaration//GEN-END:variables
}
