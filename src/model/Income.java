package model;

/**
 * Represents an Income transaction (money coming in).
 * Demonstrates Inheritance and Polymorphism.
 */
public class Income extends Transaction {

    public Income() {
        super();
    }

    public Income(String description, double amount, int categoryId, String transactionDate) {
        super(description, amount, categoryId, transactionDate);
    }

    public Income(int id, String description, double amount, int categoryId, String categoryName, String transactionDate) {
        super(id, description, amount, categoryId, categoryName, transactionDate);
    }

    @Override
    public String getType() {
        return "Income";
    }

    @Override
    public double getSignedAmount() {
        return getAmount();
    }
}
