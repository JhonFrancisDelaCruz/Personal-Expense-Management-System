package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Abstract base class for financial transactions (Income / Expense).
 * Demonstrates OOP Core Principles:
 * - Encapsulation (private fields, getters/setters)
 * - Abstraction (abstract class, abstract methods getType and getSignedAmount)
 * - Polymorphism (Income and Expense override getType and getSignedAmount)
 */
public abstract class Transaction {

    protected int id;
    protected String description;
    protected double amount;
    protected int categoryId;
    protected String categoryName;
    protected String transactionDate; // "yyyy-MM-dd"

    public Transaction() {
        this.transactionDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    public Transaction(String description, double amount, int categoryId, String transactionDate) {
        this.description = description;
        this.amount = amount;
        this.categoryId = categoryId;
        this.transactionDate = (transactionDate != null && !transactionDate.trim().isEmpty())
                ? transactionDate
                : LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    public Transaction(int id, String description, double amount, int categoryId, String categoryName, String transactionDate) {
        this.id = id;
        this.description = description;
        this.amount = amount;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.transactionDate = (transactionDate != null && !transactionDate.trim().isEmpty())
                ? transactionDate
                : LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    // Abstract methods to be overridden by subclasses (Polymorphism)
    public abstract String getType();
    public abstract double getSignedAmount();

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescription() {
        return description != null ? description : "";
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName != null ? categoryName : "Uncategorized";
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(String transactionDate) {
        this.transactionDate = transactionDate;
    }
}
