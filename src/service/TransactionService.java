package service;

import dao.TransactionDAO;
import model.Income;
import model.Transaction;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import model.Expense;

/**
 * Service layer handling validation and business rules for Transactions.
 * Demonstrates Abstraction: GUI only talks to this service and never executes SQL directly.
 */
public class TransactionService {

    private final TransactionDAO transactionDAO;

    public TransactionService() {
        this.transactionDAO = new TransactionDAO();
    }

    public List<Transaction> getAllTransactions() {
        return transactionDAO.getAllTransactions();
    }

    public List<Transaction> getRecentTransactions(int limit) {
        return transactionDAO.getRecentTransactions(limit);
    }

    public List<Transaction> searchTransactions(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllTransactions();
        }
        return transactionDAO.searchTransactions(keyword.trim());
    }

    public List<Transaction> getTransactionsByPeriod(int year, int month) {
        return transactionDAO.getTransactionsByPeriod(year, month);
    }

    public Transaction getTransactionById(int id) {
        return transactionDAO.getTransactionById(id);
    }

    public void addTransaction(String description, double amount, String type, int categoryId, String date) throws Exception {
        validateTransaction(description, amount, type, categoryId, date);

        Transaction transaction;
        if ("Income".equalsIgnoreCase(type)) {
            transaction = new Income(description.trim(), amount, categoryId, date.trim());
        } else {
            transaction = new Expense(description.trim(), amount, categoryId, date.trim());
        }

        boolean success = transactionDAO.addTransaction(transaction);
        if (!success) {
            throw new SQLException("Failed to save transaction to database.");
        }
    }

    public void updateTransaction(int id, String description, double amount, String type, int categoryId, String date) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid transaction ID.");
        }
        validateTransaction(description, amount, type, categoryId, date);

        Transaction transaction;
        if ("Income".equalsIgnoreCase(type)) {
            transaction = new Income(id, description.trim(), amount, categoryId, null, date.trim());
        } else {
            transaction = new Expense(id, description.trim(), amount, categoryId, null, date.trim());
        }

        boolean success = transactionDAO.updateTransaction(transaction);
        if (!success) {
            throw new SQLException("Failed to update transaction in database.");
        }
    }

    public void deleteTransaction(int id) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid transaction ID.");
        }
        boolean success = transactionDAO.deleteTransaction(id);
        if (!success) {
            throw new SQLException("Failed to delete transaction.");
        }
    }

    public double getTotalBalance() {
        return transactionDAO.getTotalBalance();
    }

    public double getTotalIncome() {
        return transactionDAO.getTotalIncome();
    }

    public double getTotalExpense() {
        return transactionDAO.getTotalExpenses();
    }

    public int getTransactionCount() {
        return transactionDAO.getTotalCount();
    }

    public double getMonthlyExpenseTotal(int year, int month) {
        return transactionDAO.getMonthlyExpenseTotal(year, month);
    }

    public double getMonthlyIncomeTotal(int year, int month) {
        return transactionDAO.getMonthlyIncomeTotal(year, month);
    }

    public Map<String, Double> getExpenseBreakdownByCategory(int year, int month) {
        return transactionDAO.getExpenseBreakdownByCategory(year, month);
    }

    public List<String> getAvailablePeriods() {
        return transactionDAO.getAvailablePeriods();
    }

    private void validateTransaction(String description, double amount, String type, int categoryId, String date) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        if (description.trim().length() > 100) {
            throw new IllegalArgumentException("Description must not exceed 100 characters.");
        }
        if (amount <= 0.0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (categoryId <= 0) {
            throw new IllegalArgumentException("Please select a valid category.");
        }
        if (!"Income".equalsIgnoreCase(type) && !"Expense".equalsIgnoreCase(type)) {
            throw new IllegalArgumentException("Type must be either 'Income' or 'Expense'.");
        }
        if (date == null || date.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction date cannot be empty.");
        }
        try {
            LocalDate.parse(date.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date must be in the format YYYY-MM-DD (e.g. 2026-11-24).");
        }
    }
}
