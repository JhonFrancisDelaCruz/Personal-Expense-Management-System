package model;

import java.math.BigDecimal;

/**
 * Represents a savings goal.
 */
public class Savings {

    private int id;
    private String name;
    private BigDecimal targetAmount;
    private BigDecimal currentAmount;

    public Savings() {
    }

    public Savings(int id, String name, BigDecimal targetAmount, BigDecimal currentAmount) {
        this.id = id;
        this.name = name;
        this.targetAmount = targetAmount;
        this.currentAmount = currentAmount;
    }

    public Savings(String name, BigDecimal targetAmount) {
        this.name = name;
        this.targetAmount = targetAmount;
        this.currentAmount = BigDecimal.ZERO;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getTargetAmount() {
        return targetAmount;
    }

    public void setTargetAmount(BigDecimal targetAmount) {
        this.targetAmount = targetAmount;
    }

    public BigDecimal getCurrentAmount() {
        return currentAmount;
    }

    public void setCurrentAmount(BigDecimal currentAmount) {
        this.currentAmount = currentAmount;
    }

    public BigDecimal getRemaining() {
        if (targetAmount == null || currentAmount == null) {
            return BigDecimal.ZERO;
        }
        return targetAmount.subtract(currentAmount);
    }

    /** Progress toward the goal as a percentage (0–100+). */
    public double getProgressPercent() {
        if (targetAmount == null || targetAmount.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        return currentAmount.doubleValue() / targetAmount.doubleValue() * 100.0;
    }

    @Override
    public String toString() {
        return name + " " + currentAmount + "/" + targetAmount;
    }
}
