package dao;

import database.DatabaseConnection;
import model.Budget;
import model.Session;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BudgetDAO {

    public List<Budget> getAll() throws SQLException {
        List<Budget> list = new ArrayList<>();
        String sql =
            "SELECT b.id, b.category_id, c.category_name, b.monthly_limit, "
          + "COALESCE((SELECT SUM(t.amount) FROM transactions t "
          + "  WHERE t.type = 'Expense' AND t.category_id = b.category_id "
          + "  AND t.user_id = b.user_id "
          + "  AND YEAR(t.transaction_date) = YEAR(CURDATE()) "
          + "  AND MONTH(t.transaction_date) = MONTH(CURDATE())), 0) AS spent "
          + "FROM budgets b "
          + "JOIN categories c ON c.id = b.category_id "
          + "WHERE b.user_id = ? "
          + "ORDER BY c.category_name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, Session.getUserId());
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    BigDecimal limit = rs.getBigDecimal("monthly_limit");
                    BigDecimal spent = rs.getBigDecimal("spent");
                    list.add(new Budget(
                            rs.getInt("id"),
                            rs.getString("category_name"),
                            limit,
                            spent,
                            limit.subtract(spent)
                    ));
                }
            }
        }
        return list;
    }

    public int insert(int categoryId, BigDecimal limit) throws SQLException {
        String sql = "INSERT INTO budgets (user_id, category_id, monthly_limit) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setInt(1, Session.getUserId());
            pst.setInt(2, categoryId);
            pst.setBigDecimal(3, limit);
            pst.executeUpdate();
            try (ResultSet keys = pst.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean update(int id, int categoryId, BigDecimal limit) throws SQLException {
        String sql = "UPDATE budgets SET category_id = ?, monthly_limit = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, categoryId);
            pst.setBigDecimal(2, limit);
            pst.setInt(3, id);
            pst.setInt(4, Session.getUserId());
            return pst.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM budgets WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, id);
            pst.setInt(2, Session.getUserId());
            return pst.executeUpdate() > 0;
        }
    }

    public BigDecimal getTotalLimit() throws SQLException {
        String sql = "SELECT COALESCE(SUM(monthly_limit), 0) FROM budgets WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, Session.getUserId());
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    public boolean existsForCategory(int categoryId) throws SQLException {
        String sql = "SELECT 1 FROM budgets WHERE category_id = ? AND user_id = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, categoryId);
            pst.setInt(2, Session.getUserId());
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        }
    }
}
