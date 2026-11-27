package model;

import java.math.BigDecimal;

/**
 * Represents a monthly spending limit for a category.
 * Columns match the Budget List table: Category, Limit, Spent, Remaining.
 */
public class Budget {

    private int id;
    private String category;
    private BigDecimal limit;
    private BigDecimal spent;
    private BigDecimal remaining;

    public Budget() {
    }

    public Budget(int id, String category, BigDecimal limit,
                  BigDecimal spent, BigDecimal remaining) {
        this.id = id;
        this.category = category;
        this.limit = limit;
        this.spent = spent;
        this.remaining = remaining;
    }

    public Budget(String category, BigDecimal limit) {
        this.category = category;
        this.limit = limit;
        this.spent = BigDecimal.ZERO;
        this.remaining = limit;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getLimit() {
        return limit;
    }

    public void setLimit(BigDecimal limit) {
        this.limit = limit;
    }

    public BigDecimal getSpent() {
        return spent;
    }

    public void setSpent(BigDecimal spent) {
        this.spent = spent;
        if (this.limit != null && spent != null) {
            this.remaining = this.limit.subtract(spent);
        }
    }

    public BigDecimal getRemaining() {
        return remaining;
    }

    public void setRemaining(BigDecimal remaining) {
        this.remaining = remaining;
    }

    /** Percentage of the limit that has been spent (0–100+). */
    public double getSpentPercent() {
        if (limit == null || limit.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        return spent.doubleValue() / limit.doubleValue() * 100.0;
    }

    @Override
    public String toString() {
        return category + " limit=" + limit + " spent=" + spent;
    }
}
