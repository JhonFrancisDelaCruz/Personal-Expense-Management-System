package service;

import dao.CategoryDAO;
import model.Category;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer handling validation and business rules for Categories.
 * Throws IllegalArgumentException or IllegalStateException with user-friendly messages for the UI.
 */
public class CategoryService {

    private final CategoryDAO categoryDAO;

    public CategoryService() {
        this.categoryDAO = new CategoryDAO();
    }

    public List<Category> getAllCategories() {
        return categoryDAO.getAllCategories();
    }

    public List<Category> getCategoriesByType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return getAllCategories();
        }
        return categoryDAO.getCategoriesByType(type.trim());
    }

    public Category getCategoryById(int id) {
        return categoryDAO.getCategoryById(id);
    }

    public void addCategory(String name, String type) throws Exception {
        validateCategory(name, type);

        // Check for duplicates
        Category existing = categoryDAO.getCategoryByNameAndType(name.trim(), type);
        if (existing != null) {
            throw new IllegalArgumentException("A " + type + " category named '" + name.trim() + "' already exists.");
        }

        Category category = new Category(name.trim(), type);
        boolean success = categoryDAO.addCategory(category);
        if (!success) {
            throw new SQLException("Failed to save category to database.");
        }
    }

    public void updateCategory(int id, String name, String type) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }
        validateCategory(name, type);

        Category existing = categoryDAO.getCategoryByNameAndType(name.trim(), type);
        if (existing != null && existing.getId() != id) {
            throw new IllegalArgumentException("Another " + type + " category named '" + name.trim() + "' already exists.");
        }

        Category category = new Category(id, name.trim(), type);
        boolean success = categoryDAO.updateCategory(category);
        if (!success) {
            throw new SQLException("Failed to update category.");
        }
    }

    public void deleteCategory(int id) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        if (categoryDAO.hasTransactions(id)) {
            throw new IllegalStateException("Cannot delete this category because transactions are currently attached to it.");
        }

        boolean success = categoryDAO.deleteCategory(id);
        if (!success) {
            throw new SQLException("Failed to delete category.");
        }
    }

    private void validateCategory(String name, String type) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        if (name.trim().length() > 50) {
            throw new IllegalArgumentException("Category name must not exceed 50 characters.");
        }
        if (!"Income".equalsIgnoreCase(type) && !"Expense".equalsIgnoreCase(type)) {
            throw new IllegalArgumentException("Category type must be either 'Income' or 'Expense'.");
        }
    }
}
