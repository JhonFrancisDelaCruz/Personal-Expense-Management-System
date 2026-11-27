
package view;

public class BudgetSavings extends javax.swing.JPanel {

    private final dao.BudgetDAO budgetDAO = new dao.BudgetDAO();
    private final java.util.List<model.Budget> currentBudgets = new java.util.ArrayList<>();

    public BudgetSavings() {
        initComponents();
        setupDynamicLayout();
        refreshData();
    }

    public void refreshData() {
        try {
            currentBudgets.clear();
            currentBudgets.addAll(budgetDAO.getAll());

            javax.swing.table.DefaultTableModel m = (javax.swing.table.DefaultTableModel) jTable1.getModel();
            m.setRowCount(0);

            java.math.BigDecimal totalLimit = java.math.BigDecimal.ZERO;
            java.math.BigDecimal totalSpent = java.math.BigDecimal.ZERO;

            for (model.Budget b : currentBudgets) {
                totalLimit = totalLimit.add(b.getLimit());
                totalSpent = totalSpent.add(b.getSpent());
                m.addRow(new Object[]{
                    b.getCategory(),
                    String.format("\u20b1%,.2f", b.getLimit()),
                    String.format("\u20b1%,.2f", b.getSpent()),
                    String.format("\u20b1%,.2f", b.getRemaining())
                });
            }

            java.math.BigDecimal remaining = totalLimit.subtract(totalSpent);
            Total.setText(String.format("\u20b1%,.2f", totalLimit));
            Total1.setText(String.format("\u20b1%,.2f", totalSpent));
            Total2.setText(String.format("\u20b1%,.2f", remaining));
            date.setText("This month");
            date1.setText("This month");
            date2.setText("This month");

            // Update the three category progress bars (Food, Transportation, Bills)
            updateBar(jProgressBar2, jLabel8, "Food");
            updateBar(jProgressBar3, jLabel9, "Transportation");
            updateBar(jProgressBar4, jLabel10, "Bills");
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to load budgets: " + ex.getMessage(),
                    "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBar(javax.swing.JProgressBar bar, javax.swing.JLabel label, String category) {
        model.Budget found = null;
        for (model.Budget b : currentBudgets) {
            if (category.equalsIgnoreCase(b.getCategory())) {
                found = b;
                break;
            }
        }
        if (found == null) {
            label.setText(category);
            bar.setValue(0);
            bar.setString("No budget");
            bar.setStringPainted(true);
            return;
        }
        int pct = (int) Math.min(100, Math.max(0, Math.round(found.getSpentPercent())));
        label.setText(category);
        bar.setValue(pct);
        bar.setString(String.format("\u20b1%,.0f / \u20b1%,.0f (%d%%)",
                found.getSpent(), found.getLimit(), pct));
        bar.setStringPainted(true);
    }

    private void openBudgetDialog() {
        javax.swing.JComboBox<model.Category> categoryBox = new javax.swing.JComboBox<>();
        try {
            for (model.Category c : new dao.CategoryDAO().getCategoriesByType("Expense")) {
                categoryBox.addItem(c);
            }
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Failed to load categories: " + ex.getMessage(),
                    "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (categoryBox.getItemCount() == 0) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "No expense categories found. Add categories first.",
                    "Add Budget", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        javax.swing.JTextField limitField = new javax.swing.JTextField(20);

        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(0, 1, 0, 6));
        form.add(new javax.swing.JLabel("Category"));
        form.add(categoryBox);
        form.add(new javax.swing.JLabel("Monthly Limit (\u20b1)"));
        form.add(limitField);

        while (true) {
            int choice = javax.swing.JOptionPane.showConfirmDialog(this, form, "Add Budget",
                    javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
            if (choice != javax.swing.JOptionPane.OK_OPTION) {
                return;
            }
            model.Category selected = (model.Category) categoryBox.getSelectedItem();
            double limit;
            try {
                limit = Double.parseDouble(limitField.getText().replace(",", "").trim());
            } catch (NumberFormatException ex) {
                limit = Double.NaN;
            }
            if (selected == null || Double.isNaN(limit) || limit <= 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Select a category and enter a limit greater than 0.", "Add Budget",
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                continue;
            }

            try {
                if (budgetDAO.existsForCategory(selected.getId())) {
                    javax.swing.JOptionPane.showMessageDialog(this,
                            "A budget for that category already exists.", "Add Budget",
                            javax.swing.JOptionPane.WARNING_MESSAGE);
                    continue;
                }
                budgetDAO.insert(selected.getId(), java.math.BigDecimal.valueOf(limit));
                refreshData();
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Failed to save budget: " + ex.getMessage(),
                        "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
            return;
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

        setupCard(jPanel4, jPanel5, cardType, Total, date, new java.awt.Color(0, 153, 255));   // Total Budget (Blue)
        setupCard(jPanel6, jPanel7, cardType1, Total1, date1, new java.awt.Color(255, 102, 102)); // Total Spent (Red)
        setupCard(jPanel9, jPanel10, cardType2, Total2, date2, new java.awt.Color(0, 204, 102)); // Remaining Budget (Green)

        jPanel8.add(jPanel4);
        jPanel8.add(jPanel6);
        jPanel8.add(jPanel9);

        // 2. Center Vertical Section
        javax.swing.JPanel centerContainer = new javax.swing.JPanel();
        centerContainer.setOpaque(false);
        centerContainer.setLayout(new javax.swing.BoxLayout(centerContainer, javax.swing.BoxLayout.Y_AXIS));

        // Budget List Header
        javax.swing.JPanel listHeader = new javax.swing.JPanel(new java.awt.BorderLayout());
        listHeader.setOpaque(false);
        listHeader.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        javax.swing.JPanel titles = new javax.swing.JPanel();
        titles.setOpaque(false);
        titles.setLayout(new javax.swing.BoxLayout(titles, javax.swing.BoxLayout.Y_AXIS));

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", java.awt.Font.BOLD, 16));
        jLabel1.setForeground(new java.awt.Color(35, 35, 35));
        jLabel1.setText("Budget List");
        jLabel1.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        jLabel3.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        jLabel3.setForeground(new java.awt.Color(110, 110, 110));
        jLabel3.setText("Monthly spending limits by category");
        jLabel3.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        titles.add(jLabel1);
        titles.add(javax.swing.Box.createRigidArea(new java.awt.Dimension(0, 2)));
        titles.add(jLabel3);

        jButton1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        jButton1.setBackground(new java.awt.Color(0, 102, 204));
        jButton1.setForeground(java.awt.Color.WHITE);
        jButton1.setFocusPainted(false);
        jButton1.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        jButton1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        listHeader.add(titles, java.awt.BorderLayout.WEST);
        // Wrap the button so it keeps its natural size instead of stretching to the header height
        javax.swing.JPanel buttonWrap = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));
        buttonWrap.setOpaque(false);
        buttonWrap.add(jButton1);
        listHeader.add(buttonWrap, java.awt.BorderLayout.EAST);
        jButton1.addActionListener(e -> openBudgetDialog());
        // Don't let the header row grow taller than its content (removes the big gap above the table)
        listHeader.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, listHeader.getPreferredSize().height));

        // Table Setup
        jTable1.setRowHeight(30);
        jTable1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        jTable1.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        jTable1.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);

        jScrollPane2.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        jScrollPane2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(225, 228, 235), 1));
        jScrollPane2.setPreferredSize(new java.awt.Dimension(0, 190));

        // Budget by Category Progress Bars
        jLabel7.setFont(new java.awt.Font("Segoe UI Black", java.awt.Font.BOLD, 15));
        jLabel7.setForeground(new java.awt.Color(35, 35, 35));
        jLabel7.setText("Budget by Category");

        jPanel1.setBackground(java.awt.Color.WHITE);
        jPanel1.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(225, 228, 235), 1),
            javax.swing.BorderFactory.createEmptyBorder(18, 24, 18, 24)
        ));
        jPanel1.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        jPanel1.setLayout(new java.awt.GridBagLayout());
        jPanel1.removeAll();

        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        gbc.insets = new java.awt.Insets(6, 6, 6, 6);

        // Row 1: Food
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0; gbc.fill = java.awt.GridBagConstraints.NONE; gbc.anchor = java.awt.GridBagConstraints.WEST;
        jLabel8.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        jLabel8.setPreferredSize(new java.awt.Dimension(130, 20));
        jPanel1.add(jLabel8, gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0; gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jProgressBar2.setPreferredSize(new java.awt.Dimension(0, 16));
        jProgressBar2.setForeground(new java.awt.Color(0, 153, 255));
        jPanel1.add(jProgressBar2, gbc);

        // Row 2: Transportation
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0; gbc.fill = java.awt.GridBagConstraints.NONE;
        jLabel9.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        jLabel9.setPreferredSize(new java.awt.Dimension(130, 20));
        jPanel1.add(jLabel9, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0; gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jProgressBar3.setPreferredSize(new java.awt.Dimension(0, 16));
        jProgressBar3.setForeground(new java.awt.Color(255, 102, 102));
        jPanel1.add(jProgressBar3, gbc);

        // Row 3: Bills
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0; gbc.fill = java.awt.GridBagConstraints.NONE;
        jLabel10.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        jLabel10.setPreferredSize(new java.awt.Dimension(130, 20));
        jPanel1.add(jLabel10, gbc);

        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1.0; gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jProgressBar4.setPreferredSize(new java.awt.Dimension(0, 16));
        jProgressBar4.setForeground(new java.awt.Color(0, 204, 102));
        jPanel1.add(jProgressBar4, gbc);

        // Assemble centerContainer
        centerContainer.add(listHeader);
        centerContainer.add(javax.swing.Box.createRigidArea(new java.awt.Dimension(0, 10)));
        centerContainer.add(jScrollPane2);
        centerContainer.add(javax.swing.Box.createRigidArea(new java.awt.Dimension(0, 18)));
        centerContainer.add(jLabel7);
        centerContainer.add(javax.swing.Box.createRigidArea(new java.awt.Dimension(0, 8)));
        centerContainer.add(jPanel1);

        removeAll();
        add(jPanel8, java.awt.BorderLayout.NORTH);
        add(centerContainer, java.awt.BorderLayout.CENTER);
        revalidate();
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

        jTextField1 = new javax.swing.JTextField();
        jRadioButton1 = new javax.swing.JRadioButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel2 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jProgressBar2 = new javax.swing.JProgressBar();
        jProgressBar3 = new javax.swing.JProgressBar();
        jProgressBar4 = new javax.swing.JProgressBar();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel8 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        cardType = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        Total = new javax.swing.JLabel();
        date = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        cardType1 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        Total1 = new javax.swing.JLabel();
        date1 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        cardType2 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        Total2 = new javax.swing.JLabel();
        date2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();

        jTextField1.setText("jTextField1");

        jRadioButton1.setText("jRadioButton1");

        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setText("Budget by Category");

        jLabel8.setText("Food");

        jLabel9.setText("Transportation");

        jLabel10.setText("Bills");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Category", "Limit	", "Spent", "Remaining"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10)
                    .addComponent(jLabel9)
                    .addComponent(jProgressBar4, javax.swing.GroupLayout.PREFERRED_SIZE, 1129, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jProgressBar3, javax.swing.GroupLayout.PREFERRED_SIZE, 1129, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8)
                    .addComponent(jLabel7)
                    .addComponent(jProgressBar2, javax.swing.GroupLayout.PREFERRED_SIZE, 1129, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(15, Short.MAX_VALUE))
            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 269, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jProgressBar2, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel9)
                .addGap(2, 2, 2)
                .addComponent(jProgressBar3, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jProgressBar4, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(23, Short.MAX_VALUE))
        );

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

        Total.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        Total.setText("148,560.00");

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
                    .addComponent(Total)
                    .addComponent(date))
                .addContainerGap(176, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addComponent(cardType, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Total)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(date)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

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

        Total1.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        Total1.setText("148,560.00");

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
                    .addComponent(Total1)
                    .addComponent(date1))
                .addContainerGap(176, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addComponent(cardType1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Total1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(date1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel9.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        cardType2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cardType2.setForeground(new java.awt.Color(102, 102, 102));
        cardType2.setText("Remaining Budget");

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

        Total2.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        Total2.setText("148,560.00");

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
                    .addComponent(Total2)
                    .addComponent(date2))
                .addContainerGap(176, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addComponent(cardType2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Total2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(date2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(1, 1, 1)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel1.setText("Budget List");

        jButton1.setText("+ Add Budget");

        jLabel3.setText("Monthly spending limits by category");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton1))
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel1)
                    .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jButton1))
                .addGap(18, 18, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(21, 21, 21))
        );

        jScrollPane1.setViewportView(jPanel2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1195, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 665, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Total;
    private javax.swing.JLabel Total1;
    private javax.swing.JLabel Total2;
    private javax.swing.JLabel cardType;
    private javax.swing.JLabel cardType1;
    private javax.swing.JLabel cardType2;
    private javax.swing.JLabel date;
    private javax.swing.JLabel date1;
    private javax.swing.JLabel date2;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel3;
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
    private javax.swing.JProgressBar jProgressBar2;
    private javax.swing.JProgressBar jProgressBar3;
    private javax.swing.JProgressBar jProgressBar4;
    private javax.swing.JRadioButton jRadioButton1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
