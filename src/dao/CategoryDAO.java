package dao;

import database.DatabaseConnection;
import model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    /** All categories, ordered by type then name. */
    public List<Category> getAllCategories() throws SQLException {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT id, category_name, type FROM categories "
                   + "ORDER BY type, category_name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                categories.add(mapRow(rs));
            }
        }
        return categories;
    }

    /** Categories of a given type ("Income" or "Expense"). */
    public List<Category> getCategoriesByType(String type) throws SQLException {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT id, category_name, type "
                   + "FROM categories WHERE type = ? "
                   + "ORDER BY category_name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, type);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    categories.add(mapRow(rs));
                }
            }
        }
        return categories;
    }

    public Category getById(int id) throws SQLException {
        String sql = "SELECT id, category_name, type FROM categories WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Insert a new category.
     * @return generated id, or -1 on failure
     */
    public int insert(Category category) throws SQLException {
        String sql = "INSERT INTO categories (category_name, type) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pst.setString(1, category.getCategoryName());
            pst.setString(2, category.getType());
            pst.executeUpdate();

            try (ResultSet keys = pst.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public boolean update(int id, String name, String type) throws SQLException {
        String sql = "UPDATE categories SET category_name = ?, type = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, name);
            pst.setString(2, type);
            pst.setInt(3, id);
            return pst.executeUpdate() > 0;
        }
    }

    /**
     * Delete a category. Fails if any transaction still references it
     * (FK ON DELETE RESTRICT).
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM categories WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, id);
            return pst.executeUpdate() > 0;
        }
    }

    /** True if a category with the same name and type already exists. */
    public boolean exists(String name, String type) throws SQLException {
        String sql = "SELECT 1 FROM categories WHERE category_name = ? AND type = ? LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, name);
            pst.setString(2, type);

            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** True if at least one transaction uses this category. */
    public boolean isUsedByTransactions(int categoryId) throws SQLException {
        String sql = "SELECT 1 FROM transactions WHERE category_id = ? LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, categoryId);

            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(
                rs.getInt("id"),
                rs.getString("category_name"),
                rs.getString("type")
        );
    }
}
