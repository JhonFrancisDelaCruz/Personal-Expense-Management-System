package dao;

import database.DatabaseConnection;
import model.Expense;
import model.Income;
import model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles all SQL operations for the 'transactions' table in MySQL (XAMPP).
 * Uses Polymorphism to instantiate Income or Expense objects as Transaction.
 */
public class TransactionDAO {

    private static final Logger LOGGER = Logger.getLogger(TransactionDAO.class.getName());

    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String description = rs.getString("description");
        double amount = rs.getDouble("amount");
        String type = rs.getString("type");
        int categoryId = rs.getInt("category_id");
        String categoryName = rs.getString("category_name");
        String date = rs.getString("transaction_date");

        if (categoryName == null || categoryName.trim().isEmpty()) {
            categoryName = "Uncategorized";
        }

        if ("Income".equalsIgnoreCase(type)) {
            return new Income(id, description, amount, categoryId, categoryName, date);
        } else {
            return new Expense(id, description, amount, categoryId, categoryName, date);
        }
    }

    public List<Transaction> getAllTransactions() {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.id, t.description, t.amount, t.type, t.category_id, c.category_name, t.transaction_date "
                   + "FROM transactions t "
                   + "LEFT JOIN categories c ON t.category_id = c.id "
                   + "ORDER BY t.transaction_date DESC, t.id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching all transactions: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Transaction> getRecentTransactions(int limit) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.id, t.description, t.amount, t.type, t.category_id, c.category_name, t.transaction_date "
                   + "FROM transactions t "
                   + "LEFT JOIN categories c ON t.category_id = c.id "
                   + "ORDER BY t.transaction_date DESC, t.id DESC LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToTransaction(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching recent transactions: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Transaction> searchTransactions(String keyword) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.id, t.description, t.amount, t.type, t.category_id, c.category_name, t.transaction_date "
                   + "FROM transactions t "
                   + "LEFT JOIN categories c ON t.category_id = c.id "
                   + "WHERE LOWER(t.description) LIKE ? OR LOWER(c.category_name) LIKE ? OR LOWER(t.type) LIKE ? "
                   + "ORDER BY t.transaction_date DESC, t.id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String term = "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";
            ps.setString(1, term);
            ps.setString(2, term);
            ps.setString(3, term);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToTransaction(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error searching transactions: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Transaction> getTransactionsByPeriod(int year, int month) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.id, t.description, t.amount, t.type, t.category_id, c.category_name, t.transaction_date "
                   + "FROM transactions t "
                   + "LEFT JOIN categories c ON t.category_id = c.id "
                   + "WHERE YEAR(t.transaction_date) = ? AND MONTH(t.transaction_date) = ? "
                   + "ORDER BY t.transaction_date DESC, t.id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, year);
            ps.setInt(2, month);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToTransaction(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching transactions by period: " + e.getMessage(), e);
        }
        return list;
    }

    public Transaction getTransactionById(int id) {
        String sql = "SELECT t.id, t.description, t.amount, t.type, t.category_id, c.category_name, t.transaction_date "
                   + "FROM transactions t "
                   + "LEFT JOIN categories c ON t.category_id = c.id "
                   + "WHERE t.id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTransaction(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching transaction by ID: " + e.getMessage(), e);
        }
        return null;
    }

    public boolean addTransaction(Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions (description, amount, type, category_id, transaction_date) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, t.getDescription().trim());
            ps.setDouble(2, t.getAmount());
            ps.setString(3, t.getType());
            ps.setInt(4, t.getCategoryId());
            ps.setString(5, t.getTransactionDate());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        t.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean updateTransaction(Transaction t) throws SQLException {
        String sql = "UPDATE transactions SET description = ?, amount = ?, type = ?, category_id = ?, transaction_date = ? "
                   + "WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, t.getDescription().trim());
            ps.setDouble(2, t.getAmount());
            ps.setString(3, t.getType());
            ps.setInt(4, t.getCategoryId());
            ps.setString(5, t.getTransactionDate());
            ps.setInt(6, t.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteTransaction(int id) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public double getTotalBalance() {
        String sql = "SELECT COALESCE(SUM(CASE WHEN type = 'Income' THEN amount ELSE -amount END), 0) AS total "
                   + "FROM transactions";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error calculating total balance: " + e.getMessage(), e);
        }
        return 0.0;
    }

    public double getTotalIncome() {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM transactions WHERE type = 'Income'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error calculating total income: " + e.getMessage(), e);
        }
        return 0.0;
    }

    public double getTotalExpenses() {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM transactions WHERE type = 'Expense'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error calculating total expenses: " + e.getMessage(), e);
        }
        return 0.0;
    }

    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM transactions";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting transaction count: " + e.getMessage(), e);
        }
        return 0;
    }

    public double getMonthlyExpenseTotal(int year, int month) {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM transactions "
                   + "WHERE type = 'Expense' AND YEAR(transaction_date) = ? AND MONTH(transaction_date) = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, year);
            ps.setInt(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error calculating monthly expenses: " + e.getMessage(), e);
        }
        return 0.0;
    }

    public double getMonthlyIncomeTotal(int year, int month) {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM transactions "
                   + "WHERE type = 'Income' AND YEAR(transaction_date) = ? AND MONTH(transaction_date) = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, year);
            ps.setInt(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error calculating monthly income: " + e.getMessage(), e);
        }
        return 0.0;
    }

    public Map<String, Double> getExpenseBreakdownByCategory(int year, int month) {
        Map<String, Double> map = new LinkedHashMap<>();
        String sql = "SELECT COALESCE(c.category_name, 'Uncategorized') AS category_name, SUM(t.amount) AS total "
                   + "FROM transactions t "
                   + "LEFT JOIN categories c ON t.category_id = c.id "
                   + "WHERE t.type = 'Expense' AND YEAR(t.transaction_date) = ? AND MONTH(t.transaction_date) = ? "
                   + "GROUP BY c.category_name "
                   + "ORDER BY total DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, year);
            ps.setInt(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("category_name"), rs.getDouble("total"));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting category expense breakdown: " + e.getMessage(), e);
        }
        return map;
    }

    public List<String> getAvailablePeriods() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT DATE_FORMAT(transaction_date, '%Y-%m') AS period "
                   + "FROM transactions ORDER BY period DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(rs.getString("period"));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting available periods: " + e.getMessage(), e);
        }
        return list;
    }
}
