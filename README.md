# Personal Expense Management System (OutFlow)

Java Swing + MySQL (XAMPP) + JDBC, built for NetBeans.

## How to run (XAMPP)
1. Open **XAMPP Control Panel** -> Start **MySQL** (Apache is only needed for phpMyAdmin).
2. Open http://localhost/phpmyadmin -> **Import** tab -> choose `database/personal_expense_db.sql` -> **Go**.
   This creates the `personal_expense_db` database, the `categories` and `transactions` tables, and the sample categories. Safe to import again.
3. In NetBeans: right-click **Libraries** -> *Add JAR/Folder* -> select `libraries/mysql-connector-j.jar`
   (download "Platform Independent" from https://dev.mysql.com/downloads/connector/j/ and put the jar in `libraries/`).
4. Press **Run** (F6). Main class: `Main`.

XAMPP's default login is user `root` with an empty password. If yours is different, change it in
`src/database/DatabaseConnection.java` (URL, USER, PASSWORD).

## Pages
- **Dashboard** - totals, quick actions (Add Income / Add Expense), monthly expense progress bar, recent transactions.
- **Transactions** - add, update, delete, search, clear. Click a table row to edit it. Date format: `yyyy-MM-dd`.
- **Categories** - add, update, delete. A category that has transactions cannot be deleted.
- **Reports** - pick a month: income, expenses, remaining balance and expense breakdown by category.

## Structure
```
src/Main.java                 starts the app
src/model/                    Transaction (abstract parent), Income, Expense, Category
src/database/                 DatabaseConnection (JDBC)
src/dao/                      TransactionDAO, CategoryDAO  (all SQL)
src/service/                  TransactionService, CategoryService  (validation / business logic)
src/view/                     MainFrame (CardLayout), DashboardPanel, TransactionPanel, CategoryPanel, ReportsPanel
src/components/               Sidebar, SummaryCard, TransactionTable, UI (colors/fonts/messages)
database/personal_expense_db.sql
libraries/                    put mysql-connector-j.jar here
```

## OOP summary (for the presentation)
- **Encapsulation**: private fields + getters/setters in all model classes.
- **Inheritance**: `Income` and `Expense` extend `Transaction`.
- **Polymorphism**: `getType()` and `getSignedAmount()` are overridden (income `+`, expense `-`); the DAO and service create `Income`/`Expense` objects but handle them as `Transaction`.
- **Abstraction**: the GUI never contains SQL - it calls the service, which calls the DAO.
- **Classes/objects**: constructors used to build `Category`, `Income`, `Expense` objects.
