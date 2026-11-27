CREATE DATABASE IF NOT EXISTS personal_expense_db;
USE personal_expense_db;

CREATE TABLE IF NOT EXISTS users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    username      VARCHAR(50)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    password_hash VARCHAR(64)  NOT NULL,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_username (username),
    UNIQUE KEY uq_email (email)
);

CREATE TABLE IF NOT EXISTS categories (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL,
    type          ENUM('Income','Expense') NOT NULL,
    UNIQUE KEY uq_category (category_name, type)
);

CREATE TABLE IF NOT EXISTS transactions (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    user_id          INT NOT NULL,
    description      VARCHAR(100) NOT NULL,
    amount           DECIMAL(12,2) NOT NULL,
    type             ENUM('Income','Expense') NOT NULL,
    category_id      INT NOT NULL,
    transaction_date DATE NOT NULL,
    CONSTRAINT fk_tx_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_tx_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS budgets (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT NOT NULL,
    category_id    INT NOT NULL,
    monthly_limit  DECIMAL(12,2) NOT NULL,
    UNIQUE KEY uq_budget_user_cat (user_id, category_id),
    CONSTRAINT fk_budget_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_budget_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS savings (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL,
    description  VARCHAR(100) NOT NULL,
    amount       DECIMAL(12,2) NOT NULL,
    saved_date   DATE NOT NULL,
    CONSTRAINT fk_savings_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

INSERT IGNORE INTO users (id, full_name, username, email, password_hash) VALUES
(1, 'Admin User', 'admin', 'admin@outflow.local',
 '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9');

INSERT IGNORE INTO categories (id, category_name, type) VALUES
(1, 'Food', 'Expense'),
(2, 'Transportation', 'Expense'),
(3, 'Education', 'Expense'),
(4, 'Shopping', 'Expense'),
(5, 'Bills', 'Expense'),
(6, 'Entertainment', 'Expense'),
(7, 'Other Expense', 'Expense'),
(8, 'Salary', 'Income'),
(9, 'Allowance', 'Income'),
(10, 'Freelance', 'Income'),
(11, 'Other Income', 'Income');

INSERT IGNORE INTO transactions (id, user_id, description, amount, type, category_id, transaction_date) VALUES
(1, 1, 'Monthly Allowance', 20000.00, 'Income', 9, CURDATE()),
(2, 1, 'Groceries and snacks', 1850.00, 'Expense', 1, CURDATE()),
(3, 1, 'Jeepney and Bus fare', 420.00, 'Expense', 2, CURDATE()),
(4, 1, 'Books and School Supplies', 1200.00, 'Expense', 3, CURDATE()),
(5, 1, 'Clothing and essentials', 1530.00, 'Expense', 4, CURDATE());

INSERT IGNORE INTO budgets (id, user_id, category_id, monthly_limit) VALUES
(1, 1, 1, 5000.00),
(2, 1, 2, 2000.00),
(3, 1, 5, 3000.00);

INSERT IGNORE INTO savings (id, user_id, description, amount, saved_date) VALUES
(1, 1, 'Emergency Fund deposit', 5000.00, CURDATE()),
(2, 1, 'Vacation savings', 2500.00, CURDATE());
