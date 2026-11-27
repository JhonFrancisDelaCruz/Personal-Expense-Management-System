package view;

import dao.TransactionDAO;
import java.awt.event.ActionEvent;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import javax.swing.SwingUtilities;

public class Dashboard extends javax.swing.JPanel {

    private final TransactionDAO transactionDAO = new TransactionDAO();
    private Runnable onDataChanged;

    public void setOnDataChanged(Runnable r) {
        this.onDataChanged = r;
    }

    public Dashboard() {
        initComponents();
        setupResponsiveCards();
        RecentTransactions.setRowHeight(28);
        RecentTransactions.setShowVerticalLines(false);
        RecentTransactions.setGridColor(new java.awt.Color(235, 237, 242));
        RecentTransactions.getTableHeader().setReorderingAllowed(false);
        AddTransactions.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        AddTransactions.setFocusPainted(false);
        refreshData();
    }

    private void setupResponsiveCards() {
        final int gap = 20;
        final int cardHeight = jPanel10.getComponentCount() > 0
                ? jPanel10.getComponent(0).getPreferredSize().height : 120;
        final int[] lastCols = {0};

        java.awt.event.ComponentAdapter relayout = new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int cols = getWidth() >= 900 ? 4 : 2;
                if (cols == lastCols[0]) {
                    return;
                }
                lastCols[0] = cols;
                int count = Math.max(1, jPanel10.getComponentCount());
                int rows = (count + cols - 1) / cols;
                jPanel10.setLayout(new java.awt.GridLayout(rows, cols, gap, gap));
                jPanel10.setPreferredSize(new java.awt.Dimension(200, rows * cardHeight + (rows - 1) * gap));
                jPanel10.revalidate();
            }
        };
        addComponentListener(relayout);

        // Small min/preferred width so the page can shrink with the window
        jPanel10.setMinimumSize(new java.awt.Dimension(0, 0));
        jPanel10.setPreferredSize(new java.awt.Dimension(200, cardHeight));
    }

    public void refreshData() {
        try {
            java.math.BigDecimal income = transactionDAO.getTotalIncome();
            java.math.BigDecimal expense = transactionDAO.getTotalExpense();
            java.math.BigDecimal balance = transactionDAO.getBalance();

            Total2.setText(String.format("\u20b1%,.2f", income));   // Total Income
            Total1.setText(String.format("\u20b1%,.2f", expense));  // Total Expenses
            Total3.setText(String.format("\u20b1%,.2f", balance));  // Total Balance

            // Recent transactions table
            DefaultTableModel model = (DefaultTableModel) RecentTransactions.getModel();
            model.setRowCount(0);
            List<model.Transaction> recent = transactionDAO.getRecent(10);
            for (model.Transaction t : recent) {
                model.addRow(new Object[]{
                    t.getTransactionDate() != null ? t.getTransactionDate().toString() : "",
                    t.getDescription(),
                    t.getCategoryName(),
                    String.format("\u20b1%,.2f", t.getAmount())
                });
            }

            // Monthly expense progress bars by category name
            updateProgressBar(Groceries, "Food");
            updateProgressBar(Transportation, "Transportation");
            updateProgressBar(Utilities, "Bills");
            updateProgressBar(Enterteiment, "Entertainment");

            date1.setText("This month");
            date2.setText("This month");
            date3.setText("This month");
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to load dashboard: " + ex.getMessage(),
                    "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProgressBar(javax.swing.JProgressBar bar, String categoryName) {
        try {
            java.math.BigDecimal spent = transactionDAO.getSpentInCategoryThisMonth(categoryName);
            // scale: treat 10000 as full bar for display
            int value = spent.min(new java.math.BigDecimal("10000"))
                    .multiply(new java.math.BigDecimal("100"))
                    .divide(new java.math.BigDecimal("10000"), 0, java.math.RoundingMode.HALF_UP)
                    .intValue();
            bar.setValue(Math.min(100, Math.max(0, value)));
            bar.setString(String.format("\u20b1%,.0f", spent));
            bar.setStringPainted(true);
        } catch (Exception ignored) {
            bar.setValue(0);
        }
    }

  

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jButton1 = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        Groceries = new javax.swing.JProgressBar();
        Transportation = new javax.swing.JProgressBar();
        Utilities = new javax.swing.JProgressBar();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        Enterteiment = new javax.swing.JProgressBar();
        jLabel9 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        RecentTransactions = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        cardType3 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        Total3 = new javax.swing.JLabel();
        date3 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        cardType2 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        Total2 = new javax.swing.JLabel();
        date2 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        cardType1 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        Total1 = new javax.swing.JLabel();
        date1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        AddTransactions = new javax.swing.JButton();

        jButton1.setText("jButton1");

        setBackground(new java.awt.Color(255, 255, 255));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 0, 1, 0));

        Groceries.setForeground(new java.awt.Color(0, 204, 51));

        Transportation.setForeground(new java.awt.Color(204, 51, 0));

        jLabel6.setText("Groceries");

        jLabel7.setText("Transportation");

        jLabel8.setText("Utilities");

        jLabel9.setText("Enterteiment");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(jLabel7)
                    .addComponent(jLabel8)
                    .addComponent(jLabel9))
                .addGap(31, 31, 31)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(Enterteiment, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(Groceries, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(Transportation, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(Utilities, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(Groceries, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addGap(11, 11, 11)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addComponent(Transportation, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(Utilities, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9)
                    .addComponent(Enterteiment, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        RecentTransactions.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Date", "Description", "Category", "Amount"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(RecentTransactions);
        if (RecentTransactions.getColumnModel().getColumnCount() > 0) {
            RecentTransactions.getColumnModel().getColumn(0).setPreferredWidth(50);
            RecentTransactions.getColumnModel().getColumn(2).setResizable(false);
            RecentTransactions.getColumnModel().getColumn(2).setPreferredWidth(70);
            RecentTransactions.getColumnModel().getColumn(3).setResizable(false);
            RecentTransactions.getColumnModel().getColumn(3).setPreferredWidth(50);
        }

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Monthly Expenses");

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setLayout(new java.awt.GridLayout(1, 0, 20, 0));

        cardType3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cardType3.setForeground(new java.awt.Color(102, 102, 102));
        cardType3.setText("Total Balance");

        jPanel9.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 110, Short.MAX_VALUE)
        );

        Total3.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        Total3.setText("0");

        date3.setForeground(new java.awt.Color(51, 51, 51));
        date3.setText("12.4% vs last month");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cardType3, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Total3)
                    .addComponent(date3))
                .addContainerGap(128, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(cardType3, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Total3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(date3)
                .addContainerGap())
        );

        jPanel10.add(jPanel8);

        cardType2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cardType2.setForeground(new java.awt.Color(102, 102, 102));
        cardType2.setText("Total Income");

        jPanel7.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        Total2.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        Total2.setText("0");

        date2.setForeground(new java.awt.Color(51, 51, 51));
        date2.setText("12.4% vs last month");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cardType2, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Total2)
                    .addComponent(date2))
                .addContainerGap(128, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(11, Short.MAX_VALUE)
                .addComponent(cardType2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Total2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(date2)
                .addContainerGap())
        );

        jPanel10.add(jPanel6);

        cardType1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cardType1.setForeground(new java.awt.Color(102, 102, 102));
        cardType1.setText("Total Expenses");

        jPanel5.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        Total1.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        Total1.setText("0");

        date1.setForeground(new java.awt.Color(51, 51, 51));
        date1.setText("12.4% vs last month");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cardType1, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Total1)
                    .addComponent(date1))
                .addContainerGap(128, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addComponent(cardType1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Total1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(date1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel10.add(jPanel4);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Recent Transactions");

        AddTransactions.setBackground(new java.awt.Color(0, 102, 204));
        AddTransactions.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        AddTransactions.setForeground(new java.awt.Color(255, 255, 255));
        AddTransactions.setText("+ Add Transaction");
        AddTransactions.addActionListener(this::AddTransactionsActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(AddTransactions))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel2)
                            .addComponent(jScrollPane1)
                            .addComponent(jLabel1)
                            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGap(24, 24, 24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(AddTransactions)
                .addGap(18, 18, 18)
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 276, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(17, 17, 17))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AddTransactions;
    private javax.swing.JProgressBar Enterteiment;
    private javax.swing.JProgressBar Groceries;
    private javax.swing.JTable RecentTransactions;
    private javax.swing.JLabel Total1;
    private javax.swing.JLabel Total2;
    private javax.swing.JLabel Total3;
    private javax.swing.JProgressBar Transportation;
    private javax.swing.JProgressBar Utilities;
    private javax.swing.JLabel cardType1;
    private javax.swing.JLabel cardType2;
    private javax.swing.JLabel cardType3;
    private javax.swing.JLabel date1;
    private javax.swing.JLabel date2;
    private javax.swing.JLabel date3;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables

    private void AddTransactionsActionPerformed(ActionEvent e) {
        java.awt.Window owner = SwingUtilities.getWindowAncestor(this);
        components.AddTransaction dialog = new components.AddTransaction(
                owner instanceof java.awt.Frame ? (java.awt.Frame) owner : null, true);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);   // modal: continues here once the popup closes

        if (dialog.isSaved()) {
            try {
                int catId = dialog.getCategoryId();
                if (catId <= 0) {
                    javax.swing.JOptionPane.showMessageDialog(this,
                            "Please select a category.",
                            "Add Transaction", javax.swing.JOptionPane.WARNING_MESSAGE);
                    return;
                }
                transactionDAO.insert(new model.Transaction(
                        dialog.getDescriptionText(),
                        dialog.getAmountValue(),
                        dialog.getTransactionType(),
                        catId,
                        java.time.LocalDate.parse(dialog.getDateText())
                ));
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Failed to save transaction: " + ex.getMessage(),
                        "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
            refreshData();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        }
    }
}
