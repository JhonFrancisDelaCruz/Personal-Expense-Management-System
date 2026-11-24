package model;

/**
 * Backwards compatibility alias for Expense.
 */
public class Expence extends Expense {

    public Expence() {
        super();
    }

    public Expence(String description, double amount, int categoryId, String transactionDate) {
        super(description, amount, categoryId, transactionDate);
    }

    public Expence(int id, String description, double amount, int categoryId, String categoryName, String transactionDate) {
        super(id, description, amount, categoryId, categoryName, transactionDate);
    }
}
