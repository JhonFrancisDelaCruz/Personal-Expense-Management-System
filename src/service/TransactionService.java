package service;

import dao.CategoryDAO;
import dao.TransactionDAO;
import model.Category;
import model.Transaction;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/**
 * Business-logic layer between the UI and the DAOs.
 * Performs validation so the GUI never talks to SQL directly.
 */
public class TransactionService {

    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    // ------------------------------------------------------------------ create / update

    /**
     * Validate and insert a new transaction.
     * @return the generated id
     * @throws IllegalArgumentException on validation failure
     * @throws SQLException on database error
     */
    public int addTransaction(String description, BigDecimal amount, String type,
                              int categoryId, String dateText)
            throws SQLException {

        validate(description, amount, type, categoryId, dateText);
        LocalDate date = LocalDate.parse(dateText);

        Transaction tx = new Transaction(description.trim(), amount, type, categoryId, date);
        int id = transactionDAO.insert(tx);
        if (id < 0) {
            throw new SQLException("Insert failed – no id returned.");
        }
        return id;
    }

    /**
     * Validate and update an existing transaction.
     */
    public void updateTransaction(int id, String description, BigDecimal amount,
                                  String type, int categoryId, String dateText)
            throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid transaction id.");
        }
        validate(description, amount, type, categoryId, dateText);
        LocalDate date = LocalDate.parse(dateText);

        Transaction tx = new Transaction(id, description.trim(), amount, type,
                categoryId, null, date);
        if (!transactionDAO.update(tx)) {
            throw new SQLException("Update failed – transaction not found (id=" + id + ").");
        }
    }

    public void deleteTransaction(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid transaction id.");
        }
        if (!transactionDAO.delete(id)) {
            throw new SQLException("Delete failed – transaction not found (id=" + id + ").");
        }
    }

    // ------------------------------------------------------------------ queries

    public List<Transaction> getAllTransactions() throws SQLException {
        return transactionDAO.getAll();
    }

    public List<Transaction> getRecentTransactions(int limit) throws SQLException {
        return transactionDAO.getRecent(limit);
    }

    public Transaction getTransaction(int id) throws SQLException {
        return transactionDAO.getById(id);
    }

    public BigDecimal getTotalIncome() throws SQLException {
        return transactionDAO.getTotalIncome();
    }

    public BigDecimal getTotalExpense() throws SQLException {
        return transactionDAO.getTotalExpense();
    }

    public BigDecimal getBalance() throws SQLException {
        return transactionDAO.getBalance();
    }

    public BigDecimal getIncomeForMonth(YearMonth month) throws SQLException {
        return transactionDAO.getIncomeForMonth(month);
    }

    public BigDecimal getExpenseForMonth(YearMonth month) throws SQLException {
        return transactionDAO.getExpenseForMonth(month);
    }

    public Map<String, BigDecimal> getExpenseBreakdown(YearMonth month) throws SQLException {
        return transactionDAO.getExpenseBreakdownByCategory(month);
    }

    public BigDecimal getSpentInCategoryThisMonth(String categoryName) throws SQLException {
        return transactionDAO.getSpentInCategoryThisMonth(categoryName);
    }

    // --------------------------------------------------------------- categories

    public List<Category> getCategoriesByType(String type) throws SQLException {
        return categoryDAO.getCategoriesByType(type);
    }

    public List<Category> getAllCategories() throws SQLException {
        return categoryDAO.getAllCategories();
    }

    public int addCategory(String name, String type) throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        if (!"Income".equals(type) && !"Expense".equals(type)) {
            throw new IllegalArgumentException("Type must be Income or Expense.");
        }
        if (categoryDAO.exists(name.trim(), type)) {
            throw new IllegalArgumentException("That category already exists.");
        }
        Category cat = new Category(0, name.trim(), type);
        int id = categoryDAO.insert(cat);
        if (id < 0) {
            throw new SQLException("Insert category failed.");
        }
        return id;
    }

    public void updateCategory(int id, String name, String type) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid category id.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        if (!categoryDAO.update(id, name.trim(), type)) {
            throw new SQLException("Update category failed.");
        }
    }

    public void deleteCategory(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid category id.");
        }
        if (categoryDAO.isUsedByTransactions(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete a category that still has transactions.");
        }
        if (!categoryDAO.delete(id)) {
            throw new SQLException("Delete category failed.");
        }
    }

    // --------------------------------------------------------------- validation

    private void validate(String description, BigDecimal amount, String type,
                          int categoryId, String dateText) {

        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (!"Income".equals(type) && !"Expense".equals(type)) {
            throw new IllegalArgumentException("Type must be Income or Expense.");
        }
        if (categoryId <= 0) {
            throw new IllegalArgumentException("A valid category is required.");
        }
        try {
            LocalDate.parse(dateText);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Date must be in yyyy-MM-dd format.");
        }
    }
}
