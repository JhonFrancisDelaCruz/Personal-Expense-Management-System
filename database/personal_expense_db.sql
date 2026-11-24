-- Personal Expense Management System
-- Run this whole file once in phpMyAdmin (XAMPP) or MySQL Workbench.

CREATE DATABASE IF NOT EXISTS personal_expense_db;
USE personal_expense_db;

CREATE TABLE IF NOT EXISTS categories (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL,
    type          ENUM('Income','Expense') NOT NULL,
    UNIQUE KEY uq_category (category_name, type)
);

CREATE TABLE IF NOT EXISTS transactions (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    description      VARCHAR(100) NOT NULL,
    amount           DECIMAL(12,2) NOT NULL,
    type             ENUM('Income','Expense') NOT NULL,
    category_id      INT NOT NULL,
    transaction_date DATE NOT NULL,
    CONSTRAINT fk_transaction_category
        FOREIGN KEY (category_id) REFERENCES categories(id)
        ON DELETE RESTRICT
);

-- Sample categories (ignored if they already exist)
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

-- Sample transactions for immediate testing (optional)
INSERT IGNORE INTO transactions (id, description, amount, type, category_id, transaction_date) VALUES
(1, 'Monthly Allowance', 20000.00, 'Income', 9, CURDATE()),
(2, 'Groceries and snacks', 1850.00, 'Expense', 1, CURDATE()),
(3, 'Jeepney and Bus fare', 420.00, 'Expense', 2, CURDATE()),
(4, 'Books and School Supplies', 1200.00, 'Expense', 3, CURDATE()),
(5, 'Clothing and essentials', 1530.00, 'Expense', 4, CURDATE());
