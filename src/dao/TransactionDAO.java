package dao;

import database.DatabaseConnection;
import model.Session;
import model.Transaction;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TransactionDAO {

    private static final String SELECT_JOIN =
            "SELECT t.id, t.description, t.amount, t.type, t.category_id, "
          + "c.category_name, t.transaction_date "
          + "FROM transactions t "
          + "JOIN categories c ON c.id = t.category_id ";

    public int insert(Transaction tx) throws SQLException {
        String sql = "INSERT INTO transactions "
                   + "(user_id, description, amount, type, category_id, transaction_date) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pst.setInt(1, Session.getUserId());
            pst.setString(2, tx.getDescription());
            pst.setBigDecimal(3, tx.getAmount());
            pst.setString(4, tx.getType());
            pst.setInt(5, tx.getCategoryId());
            pst.setDate(6, Date.valueOf(tx.getTransactionDate()));
            pst.executeUpdate();

            try (ResultSet keys = pst.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean update(Transaction tx) throws SQLException {
        String sql = "UPDATE transactions SET description = ?, amount = ?, type = ?, "
                   + "category_id = ?, transaction_date = ? WHERE id = ? AND user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, tx.getDescription());
            pst.setBigDecimal(2, tx.getAmount());
            pst.setString(3, tx.getType());
            pst.setInt(4, tx.getCategoryId());
            pst.setDate(5, Date.valueOf(tx.getTransactionDate()));
            pst.setInt(6, tx.getId());
            pst.setInt(7, Session.getUserId());
            return pst.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, id);
            pst.setInt(2, Session.getUserId());
            return pst.executeUpdate() > 0;
        }
    }

    public Transaction getById(int id) throws SQLException {
        String sql = SELECT_JOIN + "WHERE t.id = ? AND t.user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, id);
            pst.setInt(2, Session.getUserId());
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Transaction> getAll() throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = SELECT_JOIN + "WHERE t.user_id = ? ORDER BY t.transaction_date DESC, t.id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, Session.getUserId());
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Transaction> getRecent(int limit) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = SELECT_JOIN + "WHERE t.user_id = ? ORDER BY t.transaction_date DESC, t.id DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, Session.getUserId());
            pst.setInt(2, limit);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public BigDecimal getTotalByType(String type) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, type);
            pst.setInt(2, Session.getUserId());
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal getTotalIncome() throws SQLException { return getTotalByType("Income"); }
    public BigDecimal getTotalExpense() throws SQLException { return getTotalByType("Expense"); }
    public BigDecimal getBalance() throws SQLException { return getTotalIncome().subtract(getTotalExpense()); }

    public BigDecimal getTotalByTypeForMonth(String type, YearMonth month) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions "
                   + "WHERE type = ? AND user_id = ? AND YEAR(transaction_date) = ? AND MONTH(transaction_date) = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, type);
            pst.setInt(2, Session.getUserId());
            pst.setInt(3, month.getYear());
            pst.setInt(4, month.getMonthValue());
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal getIncomeForMonth(YearMonth month) throws SQLException {
        return getTotalByTypeForMonth("Income", month);
    }

    public BigDecimal getExpenseForMonth(YearMonth month) throws SQLException {
        return getTotalByTypeForMonth("Expense", month);
    }

    public Map<String, BigDecimal> getExpenseBreakdownByCategory(YearMonth month) throws SQLException {
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        String sql = "SELECT c.category_name, COALESCE(SUM(t.amount), 0) AS total "
                   + "FROM transactions t "
                   + "JOIN categories c ON c.id = t.category_id "
                   + "WHERE t.type = 'Expense' AND t.user_id = ? "
                   + "AND YEAR(t.transaction_date) = ? AND MONTH(t.transaction_date) = ? "
                   + "GROUP BY c.category_name ORDER BY total DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, Session.getUserId());
            pst.setInt(2, month.getYear());
            pst.setInt(3, month.getMonthValue());
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("category_name"), rs.getBigDecimal("total"));
                }
            }
        }
        return map;
    }

    public BigDecimal getSpentInCategoryThisMonth(String categoryName) throws SQLException {
        YearMonth now = YearMonth.now();
        String sql = "SELECT COALESCE(SUM(t.amount), 0) FROM transactions t "
                   + "JOIN categories c ON c.id = t.category_id "
                   + "WHERE t.type = 'Expense' AND t.user_id = ? AND c.category_name = ? "
                   + "AND YEAR(t.transaction_date) = ? AND MONTH(t.transaction_date) = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, Session.getUserId());
            pst.setString(2, categoryName);
            pst.setInt(3, now.getYear());
            pst.setInt(4, now.getMonthValue());
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Date sqlDate = rs.getDate("transaction_date");
        LocalDate date = sqlDate != null ? sqlDate.toLocalDate() : null;
        return new Transaction(
                rs.getInt("id"),
                rs.getString("description"),
                rs.getBigDecimal("amount"),
                rs.getString("type"),
                rs.getInt("category_id"),
                rs.getString("category_name"),
                date
        );
    }
}
