USE personal_expense_db;

-- 1) Users table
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

-- Demo: admin / admin123
INSERT IGNORE INTO users (id, full_name, username, email, password_hash) VALUES
(1, 'Admin User', 'admin', 'admin@outflow.local',
 '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9');

-- 2) Add user_id to data tables (ignore error if column already exists)
-- Run each ALTER separately if needed.

ALTER TABLE transactions
  ADD COLUMN user_id INT NULL AFTER id;

ALTER TABLE budgets
  ADD COLUMN user_id INT NULL AFTER id;

ALTER TABLE savings
  ADD COLUMN user_id INT NULL AFTER id;

-- Attach any existing rows to admin (user 1)
UPDATE transactions SET user_id = 1 WHERE user_id IS NULL;
UPDATE budgets SET user_id = 1 WHERE user_id IS NULL;
UPDATE savings SET user_id = 1 WHERE user_id IS NULL;

-- Make required + foreign keys (safe if already set)
ALTER TABLE transactions
  MODIFY user_id INT NOT NULL;

ALTER TABLE budgets
  MODIFY user_id INT NOT NULL;

ALTER TABLE savings
  MODIFY user_id INT NOT NULL;
