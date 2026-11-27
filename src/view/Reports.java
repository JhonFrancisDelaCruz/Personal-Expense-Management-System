
package view;

public class Reports extends javax.swing.JPanel {

    private final dao.TransactionDAO transactionDAO = new dao.TransactionDAO();
    private final dao.BudgetDAO budgetDAO = new dao.BudgetDAO();

    public Reports() {
        initComponents();
        setupDynamicLayout();
        refreshData();
    }

    public void refreshData() {
        try {
            java.time.YearMonth now = java.time.YearMonth.now();
            java.math.BigDecimal income = transactionDAO.getIncomeForMonth(now);
            java.math.BigDecimal expense = transactionDAO.getExpenseForMonth(now);
            java.math.BigDecimal balance = income.subtract(expense);
            java.math.BigDecimal totalBudget = budgetDAO.getTotalLimit();

            TotalBudget.setText(String.format("\u20b1%,.2f", totalBudget));
            TotalSpent.setText(String.format("\u20b1%,.2f", expense));
            netBalance.setText(String.format("\u20b1%,.2f", balance));
            date.setText(now.toString());
            date1.setText(now.toString());
            date2.setText(now.toString());

            // Income vs Expenses bars (relative to max of the two)
            double inc = income.doubleValue();
            double exp = expense.doubleValue();
            double max = Math.max(inc, exp);
            if (max <= 0) max = 1;
            this.income.setValue((int) Math.round(inc / max * 100));
            this.income.setString(String.format("\u20b1%,.2f", income));
            this.income.setStringPainted(true);
            this.expenses.setValue((int) Math.round(exp / max * 100));
            this.expenses.setString(String.format("\u20b1%,.2f", expense));
            this.expenses.setStringPainted(true);

            // Expense breakdown by category (top 4)
            java.util.Map<String, java.math.BigDecimal> breakdown =
                    transactionDAO.getExpenseBreakdownByCategory(now);
            javax.swing.JLabel[] nameLabels = {Food, jLabel7, jLabel8, jLabel9};
            javax.swing.JLabel[] amountLabels = {jLabel12, jLabel10, jLabel11, jLabel13};
            java.util.List<java.util.Map.Entry<String, java.math.BigDecimal>> entries =
                    new java.util.ArrayList<>(breakdown.entrySet());
            for (int i = 0; i < nameLabels.length; i++) {
                if (i < entries.size()) {
                    nameLabels[i].setText(entries.get(i).getKey());
                    amountLabels[i].setText(String.format("\u20b1%,.2f", entries.get(i).getValue()));
                } else {
                    nameLabels[i].setText("-");
                    amountLabels[i].setText("\u20b1 0.00");
                }
            }

            // Monthly summary table - last 6 months
            javax.swing.table.DefaultTableModel model =
                    (javax.swing.table.DefaultTableModel) jTable1.getModel();
            model.setRowCount(0);
            for (int i = 5; i >= 0; i--) {
                java.time.YearMonth ym = now.minusMonths(i);
                java.math.BigDecimal mi = transactionDAO.getIncomeForMonth(ym);
                java.math.BigDecimal me = transactionDAO.getExpenseForMonth(ym);
                model.addRow(new Object[]{
                    ym.toString(),
                    String.format("\u20b1%,.2f", mi),
                    String.format("\u20b1%,.2f", me)
                });
            }
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to load reports: " + ex.getMessage(),
                    "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setupDynamicLayout() {
        setLayout(new java.awt.BorderLayout(0, 18));
        setBackground(new java.awt.Color(245, 246, 250));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // 1. Top 3 Cards in dynamic GridLayout
        jPanel8.setLayout(new java.awt.GridLayout(1, 3, 18, 0));
        jPanel8.setOpaque(false);
        jPanel8.removeAll();

        setupCard(jPanel4, jPanel5, cardType, TotalBudget, date, new java.awt.Color(0, 153, 255)); // Total Budget (Blue)
        setupCard(jPanel6, jPanel7, cardType1, TotalSpent, date1, new java.awt.Color(255, 102, 102)); // Total Spent (Red)
        setupCard(jPanel9, jPanel10, cardType2, netBalance, date2, new java.awt.Color(0, 204, 102)); // Net Balance (Green)

        jPanel8.add(jPanel4);
        jPanel8.add(jPanel6);
        jPanel8.add(jPanel9);

        // 2. Middle Row: Side-by-Side Analytics Cards (GridLayout 1x2)
        javax.swing.JPanel middleRow = new javax.swing.JPanel(new java.awt.GridLayout(1, 2, 18, 0));
        middleRow.setOpaque(false);

        // Left Card: Income vs Expenses
        javax.swing.JPanel incomeExpenseCard = new javax.swing.JPanel(new java.awt.BorderLayout(0, 14));
        incomeExpenseCard.setBackground(java.awt.Color.WHITE);
        incomeExpenseCard.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(225, 228, 235), 1),
            javax.swing.BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", java.awt.Font.BOLD, 15));
        jLabel1.setForeground(new java.awt.Color(35, 35, 35));
        jLabel1.setText("Income vs Expenses");
        incomeExpenseCard.add(jLabel1, java.awt.BorderLayout.NORTH);

        javax.swing.JPanel barsPanel = new javax.swing.JPanel(new java.awt.GridLayout(2, 1, 0, 12));
        barsPanel.setOpaque(false);

        // Income Row
        javax.swing.JPanel incRow = new javax.swing.JPanel(new java.awt.BorderLayout(12, 4));
        incRow.setOpaque(false);
        jLabel4.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        jLabel4.setForeground(new java.awt.Color(50, 50, 50));
        income.setPreferredSize(new java.awt.Dimension(0, 18));
        income.setForeground(new java.awt.Color(0, 204, 102));
        incRow.add(jLabel4, java.awt.BorderLayout.NORTH);
        incRow.add(income, java.awt.BorderLayout.CENTER);

        // Expense Row
        javax.swing.JPanel expRow = new javax.swing.JPanel(new java.awt.BorderLayout(12, 4));
        expRow.setOpaque(false);
        jLabel3.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        jLabel3.setForeground(new java.awt.Color(50, 50, 50));
        expenses.setPreferredSize(new java.awt.Dimension(0, 18));
        expenses.setForeground(new java.awt.Color(255, 102, 102));
        expRow.add(jLabel3, java.awt.BorderLayout.NORTH);
        expRow.add(expenses, java.awt.BorderLayout.CENTER);

        barsPanel.add(incRow);
        barsPanel.add(expRow);
        incomeExpenseCard.add(barsPanel, java.awt.BorderLayout.CENTER);

        // Right Card: Expense Breakdown
        javax.swing.JPanel breakdownCard = new javax.swing.JPanel(new java.awt.BorderLayout(0, 14));
        breakdownCard.setBackground(java.awt.Color.WHITE);
        breakdownCard.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(225, 228, 235), 1),
            javax.swing.BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));

        jLabel5.setFont(new java.awt.Font("Segoe UI Black", java.awt.Font.BOLD, 15));
        jLabel5.setForeground(new java.awt.Color(35, 35, 35));
        jLabel5.setText("Expense Breakdown");
        breakdownCard.add(jLabel5, java.awt.BorderLayout.NORTH);

        javax.swing.JPanel itemsList = new javax.swing.JPanel(new java.awt.GridLayout(4, 1, 0, 8));
        itemsList.setOpaque(false);

        itemsList.add(createBreakdownRow(Food, jLabel12));
        itemsList.add(createBreakdownRow(jLabel7, jLabel10));
        itemsList.add(createBreakdownRow(jLabel8, jLabel11));
        itemsList.add(createBreakdownRow(jLabel9, jLabel13));

        breakdownCard.add(itemsList, java.awt.BorderLayout.CENTER);

        middleRow.add(incomeExpenseCard);
        middleRow.add(breakdownCard);

        // 3. Bottom Table Section (Financial Summary)
        javax.swing.JPanel bottomSection = new javax.swing.JPanel(new java.awt.BorderLayout(0, 8));
        bottomSection.setOpaque(false);

        jLabel14.setFont(new java.awt.Font("Segoe UI Black", java.awt.Font.BOLD, 16));
        jLabel14.setForeground(new java.awt.Color(35, 35, 35));
        jLabel14.setText("Financial Summary");
        bottomSection.add(jLabel14, java.awt.BorderLayout.NORTH);

        jTable1.setRowHeight(30);
        jTable1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        jTable1.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        jTable1.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);

        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(225, 228, 235), 1));
        jScrollPane1.setPreferredSize(new java.awt.Dimension(0, 180));
        bottomSection.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        // Center Container combining middle row and bottom section
        javax.swing.JPanel centerContainer = new javax.swing.JPanel();
        centerContainer.setOpaque(false);
        centerContainer.setLayout(new javax.swing.BoxLayout(centerContainer, javax.swing.BoxLayout.Y_AXIS));

        middleRow.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        bottomSection.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        centerContainer.add(middleRow);
        centerContainer.add(javax.swing.Box.createRigidArea(new java.awt.Dimension(0, 18)));
        centerContainer.add(bottomSection);

        removeAll();
        add(jPanel8, java.awt.BorderLayout.NORTH);
        add(centerContainer, java.awt.BorderLayout.CENTER);
        revalidate();
    }

    private javax.swing.JPanel createBreakdownRow(javax.swing.JLabel nameLabel, javax.swing.JLabel valueLabel) {
        javax.swing.JPanel row = new javax.swing.JPanel(new java.awt.BorderLayout());
        row.setOpaque(false);

        nameLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        nameLabel.setForeground(new java.awt.Color(60, 60, 60));

        valueLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        valueLabel.setForeground(new java.awt.Color(35, 35, 35));

        row.add(nameLabel, java.awt.BorderLayout.WEST);
        row.add(valueLabel, java.awt.BorderLayout.EAST);
        return row;
    }

    private void setupCard(javax.swing.JPanel card, javax.swing.JPanel accent, javax.swing.JLabel type, javax.swing.JLabel total, javax.swing.JLabel subtitle, java.awt.Color accentColor) {
        card.setBackground(java.awt.Color.WHITE);
        card.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(225, 228, 235), 1));
        card.setLayout(new java.awt.BorderLayout());

        accent.setBackground(accentColor);
        accent.setPreferredSize(new java.awt.Dimension(8, 0));

        javax.swing.JPanel infoPanel = new javax.swing.JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new javax.swing.BoxLayout(infoPanel, javax.swing.BoxLayout.Y_AXIS));
        infoPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));

        type.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        type.setForeground(new java.awt.Color(120, 120, 120));
        type.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        total.setFont(new java.awt.Font("Segoe UI Black", java.awt.Font.BOLD, 22));
        total.setForeground(new java.awt.Color(35, 35, 35));
        total.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        subtitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 11));
        subtitle.setForeground(new java.awt.Color(130, 130, 130));
        subtitle.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        infoPanel.removeAll();
        infoPanel.add(type);
        infoPanel.add(javax.swing.Box.createRigidArea(new java.awt.Dimension(0, 4)));
        infoPanel.add(total);
        infoPanel.add(javax.swing.Box.createRigidArea(new java.awt.Dimension(0, 4)));
        infoPanel.add(subtitle);

        card.removeAll();
        card.add(accent, java.awt.BorderLayout.WEST);
        card.add(infoPanel, java.awt.BorderLayout.CENTER);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel8 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        cardType = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        TotalBudget = new javax.swing.JLabel();
        date = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        cardType1 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        TotalSpent = new javax.swing.JLabel();
        date1 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        cardType2 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        netBalance = new javax.swing.JLabel();
        date2 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        expenses = new javax.swing.JProgressBar();
        income = new javax.swing.JProgressBar();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        Food = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel14 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(204, 204, 204));

        jPanel8.setLayout(new java.awt.GridLayout(1, 0, 30, 0));

        jPanel4.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        cardType.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cardType.setForeground(new java.awt.Color(102, 102, 102));
        cardType.setText("Total Budget");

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

        TotalBudget.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        TotalBudget.setText("148,560.00");

        date.setForeground(new java.awt.Color(51, 51, 51));
        date.setText("12.4% vs last month");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cardType, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(TotalBudget)
                    .addComponent(date))
                .addContainerGap(174, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addComponent(cardType, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TotalBudget)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(date)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel8.add(jPanel4);

        jPanel6.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        cardType1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cardType1.setForeground(new java.awt.Color(102, 102, 102));
        cardType1.setText("Total Spent");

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

        TotalSpent.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        TotalSpent.setText("148,560.00");

        date1.setForeground(new java.awt.Color(51, 51, 51));
        date1.setText("12.4% vs last month");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cardType1, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(TotalSpent)
                    .addComponent(date1))
                .addContainerGap(174, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addComponent(cardType1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TotalSpent)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(date1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel8.add(jPanel6);

        jPanel9.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        cardType2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cardType2.setForeground(new java.awt.Color(102, 102, 102));
        cardType2.setText("Net Balance");

        jPanel10.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        netBalance.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        netBalance.setText("148,560.00");

        date2.setForeground(new java.awt.Color(51, 51, 51));
        date2.setText("12.4% vs last month");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cardType2, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(netBalance)
                    .addComponent(date2))
                .addContainerGap(174, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addComponent(cardType2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(netBalance)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(date2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel8.add(jPanel9);

        jLabel2.setText("Monthly comparison");

        expenses.setForeground(new java.awt.Color(204, 0, 0));

        income.setForeground(new java.awt.Color(0, 204, 0));

        jLabel3.setText("Expenses");

        jLabel4.setText("Income");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(9, 9, 9)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4))
                        .addGap(16, 16, 16)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(income, javax.swing.GroupLayout.DEFAULT_SIZE, 1034, Short.MAX_VALUE)
                            .addComponent(expenses, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(income, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(expenses, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addContainerGap(30, Short.MAX_VALUE))
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Income vs Expenses");

        Food.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        Food.setText("Food");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setText("Bills");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel8.setText("Transportation");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel9.setText("Others");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setText("₱8,000 (23%)");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel11.setText("₱5,000 (14%)");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel12.setText("₱12,000 (34%)");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel13.setText("₱10,000 (29%)");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9)
                    .addComponent(jLabel8)
                    .addComponent(jLabel7)
                    .addComponent(Food))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel10, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(32, 32, 32))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel12)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel10)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel11)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel13))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(Food)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel9)))
                .addContainerGap(18, Short.MAX_VALUE))
        );

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Expense Breakdown");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Month", "Income	", "Expenses"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel14.setText("Financial Summary");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, 1158, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel5)
                            .addComponent(jLabel14))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addGap(1, 1, 1)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel14)
                .addGap(2, 2, 2)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 324, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(87, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Food;
    private javax.swing.JLabel TotalBudget;
    private javax.swing.JLabel TotalSpent;
    private javax.swing.JLabel cardType;
    private javax.swing.JLabel cardType1;
    private javax.swing.JLabel cardType2;
    private javax.swing.JLabel date;
    private javax.swing.JLabel date1;
    private javax.swing.JLabel date2;
    private javax.swing.JProgressBar expenses;
    private javax.swing.JProgressBar income;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel netBalance;
    // End of variables declaration//GEN-END:variables
}
