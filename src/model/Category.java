
package model;

public class Category {

    private int id;
    private String categoryName;
    private String type;

    public Category(int id, String categoryName, String type) {
        this.id = id;
        this.categoryName = categoryName;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getType() {
        return type;
    }

    @Override
    public String toString() {
        return categoryName;
    }
}

