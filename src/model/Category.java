package model;

import java.util.Objects;

/** A category such as "Food" (Expense) or "Salary" (Income). */
public class Category {

    private int id;
    private String categoryName;
    private String type; // "Income" or "Expense"

    public Category() {
    }

    public Category(String categoryName, String type) {
        this.categoryName = categoryName;
        this.type = type;
    }

    public Category(int id, String categoryName, String type) {
        this.id = id;
        this.categoryName = categoryName;
        this.type = type;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    /** Shown by JComboBox, so combo boxes display the category name. */
    @Override
    public String toString() {
        return categoryName != null ? categoryName : "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Category category = (Category) o;
        if (id > 0 && category.id > 0) {
            return id == category.id;
        }
        return Objects.equals(categoryName, category.categoryName) &&
               Objects.equals(type, category.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, categoryName, type);
    }
}
