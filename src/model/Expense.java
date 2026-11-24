package model;

/**
 * Represents an Expense transaction (money going out).
 * Demonstrates Inheritance and Polymorphism.
 */
public class Expense extends Transaction {

    public Expense() {
        super();
    }

    public Expense(String description, double amount, int categoryId, String transactionDate) {
        super(description, amount, categoryId, transactionDate);
    }

    public Expense(int id, String description, double amount, int categoryId, String categoryName, String transactionDate) {
        super(id, description, amount, categoryId, categoryName, transactionDate);
    }

    @Override
    public String getType() {
        return "Expense";
    }

    @Override
    public double getSignedAmount() {
        return -getAmount();
    }
}
